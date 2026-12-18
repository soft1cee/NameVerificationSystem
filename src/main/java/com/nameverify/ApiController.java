package com.nameverify;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {
    private final MemberRepository members;
    private final ScanSessionRepository sessions;

    public ApiController(MemberRepository members, ScanSessionRepository sessions) {
        this.members = members;
        this.sessions = sessions;
    }

    @GetMapping("/members")
    public List<Map<String, Object>> getMembers() {
        return members.findAll().stream()
                .sorted(Comparator.comparing(Member::getFullName, String.CASE_INSENSITIVE_ORDER))
                .map(this::memberMap).toList();
    }

    @PostMapping("/members")
    public Map<String, Object> addMember(@RequestBody Map<String, String> body) {
        String name = clean(body.get("fullName"));
        if (name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        boolean exists = members.findAll().stream().anyMatch(m -> normalize(m.getFullName()).equals(normalize(name)));
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "This name already exists");
        return memberMap(members.save(new Member(name)));
    }

    @PostMapping("/members/bulk")
    public Map<String, Object> addMembersBulk(@RequestBody Map<String, String> body) {
        String raw = body.getOrDefault("names", "");
        List<String> lines = Arrays.stream(raw.split("\\R"))
                .map(ApiController::clean).filter(n -> !n.isBlank()).distinct().toList();
        Set<String> existing = members.findAll().stream()
                .map(m -> normalize(m.getFullName())).collect(Collectors.toSet());
        int added = 0;
        for (String name : lines) {
            if (existing.add(normalize(name))) {
                members.save(new Member(name));
                added++;
            }
        }
        return Map.of("added", added, "skipped", lines.size() - added);
    }

    @PutMapping("/members/{id}")
    public Map<String, Object> updateMember(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Member m = members.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String name = clean(body.get("fullName"));
        if (name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        m.setFullName(name);
        return memberMap(members.save(m));
    }

    @DeleteMapping("/members/{id}")
    public void deleteMember(@PathVariable Long id) {
        if (!members.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        members.deleteById(id);
    }

    @PostMapping("/scan")
    public Map<String, Object> scan(@RequestBody ScanRequest request) {
        List<Member> active = members.findByActiveTrueOrderByFullNameAsc();
        if (active.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Add members before scanning");
        List<String> detected = request.detectedNames() == null ? List.of() :
                request.detectedNames().stream().map(ApiController::clean).filter(s -> !s.isBlank()).distinct().toList();

        Set<Long> matchedIds = new HashSet<>();
        Set<Integer> usedDetected = new HashSet<>();
        List<ScanResult> resultRows = new ArrayList<>();
        int found = 0, review = 0, missing = 0;

        for (Member member : active) {
            String target = normalize(member.getFullName());
            int exactIndex = -1;
            for (int i = 0; i < detected.size(); i++) {
                if (!usedDetected.contains(i) && normalize(detected.get(i)).equals(target)) {
                    exactIndex = i; break;
                }
            }
            if (exactIndex >= 0) {
                usedDetected.add(exactIndex); matchedIds.add(member.getId());
                resultRows.add(new ScanResult(member.getId(), member.getFullName(), detected.get(exactIndex), "FOUND", 1.0));
                found++;
                continue;
            }

            int bestIndex = -1;
            double bestScore = 0;
            for (int i = 0; i < detected.size(); i++) {
                if (usedDetected.contains(i)) continue;
                double score = similarity(target, normalize(detected.get(i)));
                if (score > bestScore) { bestScore = score; bestIndex = i; }
            }

            if (bestIndex >= 0 && bestScore >= 0.82) {
                usedDetected.add(bestIndex);
                matchedIds.add(member.getId());
                resultRows.add(new ScanResult(member.getId(), member.getFullName(), detected.get(bestIndex), "REVIEW", bestScore));
                review++;
            } else {
                resultRows.add(new ScanResult(member.getId(), member.getFullName(), "", "MISSING", 0));
                missing++;
            }
        }

        ScanSession session = new ScanSession(request.imageName());
        session.setTotalMembers(active.size());
        session.setTotalFound(found);
        session.setTotalMissing(missing);
        session.setTotalReview(review);
        resultRows.forEach(session::addResult);
        ScanSession saved = sessions.save(session);

        Map<String, Object> response = sessionMap(saved);
        response.put("unmatchedDetectedNames", detected.stream()
                .filter(n -> resultRows.stream().noneMatch(r -> n.equals(r.getDetectedName())))
                .toList());
        response.put("detectedCount", detected.size());
        return response;
    }

    @GetMapping("/history")
    public List<Map<String, Object>> history() {
        return sessions.findAll().stream()
                .sorted(Comparator.comparing(ScanSession::getScanDate).reversed())
                .map(this::sessionMap).toList();
    }

    @GetMapping("/history/{id}")
    public Map<String, Object> historyDetail(@PathVariable Long id) {
        ScanSession session = sessions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return sessionMap(session);
    }

    private Map<String, Object> memberMap(Member m) {
        return Map.of("id", m.getId(), "fullName", m.getFullName(), "active", m.isActive());
    }

    private Map<String, Object> sessionMap(ScanSession s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId()); map.put("scanDate", s.getScanDate());
        map.put("imageName", s.getImageName()); map.put("totalMembers", s.getTotalMembers());
        map.put("totalFound", s.getTotalFound()); map.put("totalMissing", s.getTotalMissing());
        map.put("totalReview", s.getTotalReview());
        map.put("results", s.getResults().stream().map(r -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("memberId", r.getMemberId()); row.put("expectedName", r.getExpectedName());
            row.put("detectedName", r.getDetectedName()); row.put("status", r.getStatus());
            row.put("confidence", r.getConfidence()); return row;
        }).toList());
        return map;
    }

    private static String clean(String s) { return s == null ? "" : s.trim().replaceAll("\\s+", " "); }
    private static String normalize(String s) {
        return clean(s).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", "").replaceAll("\\s+", " ").trim();
    }
    private static double similarity(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        int[] prev = new int[b.length() + 1], curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev; prev = curr; curr = t;
        }
        return 1.0 - (double) prev[b.length()] / Math.max(a.length(), b.length());
    }

    public record ScanRequest(String imageName, List<String> detectedNames) {}
}

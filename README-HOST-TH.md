# Name Verification System — เตรียม Deploy ขึ้น Host

แพ็กเกจนี้เตรียมไฟล์สำหรับ Deploy ด้วย Docker ไปยัง Render โดยใช้ H2 database
และเก็บฐานข้อมูลไว้บน Persistent Disk ที่ `/var/data` เพื่อให้ข้อมูลไม่หายเมื่อ
service restart หรือ deploy เวอร์ชันใหม่

## ไฟล์ที่เพิ่มสำหรับ Host
- `Dockerfile` — สร้าง Java 21 Spring Boot application เป็น container
- `render.yaml` — Blueprint สำหรับ Render (Singapore region)
- `.dockerignore` — ตัดไฟล์ที่ไม่จำเป็นออกจาก Docker build
- `application.properties` — อ่าน PORT และ DATA_DIR จาก environment

## วิธี Deploy ขึ้น Render

1. สมัคร/เข้าสู่ระบบ Render: https://render.com/
2. สร้าง GitHub repository ใหม่ แล้วอัปโหลดไฟล์ทั้งหมดในโฟลเดอร์นี้เข้า repository
   (ต้องให้ `Dockerfile`, `render.yaml`, `pom.xml` อยู่ที่ root ของ repository)
3. ใน Render เลือก **New + → Blueprint** แล้วเชื่อมต่อ GitHub repository
4. Render จะอ่าน `render.yaml` และแสดง service กับ persistent disk ให้ตรวจสอบ
5. กดยืนยันการสร้าง service และรอ Docker build/deploy เสร็จ
6. เปิด URL `https://ชื่อ-service.onrender.com` ที่ Render แสดงให้

หมายเหตุ: Blueprint นี้เลือก Render Starter และ Persistent Disk 1 GB เพื่อให้ฐานข้อมูล
H2 อยู่ถาวร ค่าใช้จ่าย/แผนของ Render อาจเปลี่ยนแปลงได้ โปรดตรวจสอบหน้าราคา Render
ก่อนยืนยันการสร้าง service: https://render.com/pricing

## การเก็บข้อมูล
- ข้อมูลสมาชิกและประวัติการตรวจจะเก็บใน H2 ที่ `/var/data/nameverify`
- อย่าลบ Persistent Disk หากต้องการเก็บข้อมูลเดิม
- การสำรองข้อมูลควรทำเป็นระยะ ก่อนใช้งานจริงกับข้อมูลสำคัญ

## ข้อจำกัดด้านความปลอดภัย — โปรดอ่านก่อนเปิดสาธารณะ

เวอร์ชันนี้เป็น Starter/Prototype สำหรับทดลองระบบ ยังไม่มี Login, ระบบสิทธิ์ผู้ใช้
หรือการแยกข้อมูลระหว่างผู้ใช้ ทุกคนที่เข้าถึง URL ได้อาจเห็น/แก้ไขรายชื่อและประวัติ
ในฐานข้อมูลเดียวกัน ดังนั้น **อย่าใส่ข้อมูลส่วนบุคคลหรือเปิดให้ใช้งานจริงแบบสาธารณะ**
จนกว่าจะเพิ่ม Authentication/Authorization และมาตรการความปลอดภัยก่อน

OCR ทำงานใน Browser ผ่าน Tesseract.js CDN จึงต้องมีอินเทอร์เน็ตในขณะใช้งาน OCR
ภาพที่อัปโหลดไม่ได้ถูกเก็บเป็นไฟล์ถาวร ระบบบันทึกชื่อไฟล์และผลการเปรียบเทียบ

## ทดสอบบนเครื่องก่อน Deploy (ถ้ามี Docker)

จากโฟลเดอร์โปรเจกต์ รัน:
```bash
docker build -t name-verification .
docker run --rm -p 8080:8080 -v nameverify-data:/var/data name-verification
```
จากนั้นเปิด http://localhost:8080

## เรียกใช้แบบเดิมด้วย IntelliJ
ยังคงเปิดเป็น Maven project ด้วย JDK 21 ได้เหมือนเดิม และรัน
`NameVerificationApplication.java` ได้ตาม README.md

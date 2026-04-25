<p align="center">
  <img src="https://www.must.edu.mn/media/uploads/2022/08/10/image-20220810124218-2.png" alt="SICT Logo" width="150"/>
</p>

<h1 align="center">ШИНЖЛЭХ УХААН, ТЕХНОЛОГИЙН ИХ СУРГУУЛЬ</h1>
<h2 align="center">МЭДЭЭЛЭЛ, ХОЛБООНЫ ТЕХНОЛОГИЙН СУРГУУЛЬ</h2>

---

## ЛАБОРАТОРИЙН АЖЛЫН ТАЙЛАН 12

---

**Хичээл:** F.CSA311 Программ хангамжийн бүтээлт  
**Хичээлийн жил:** 2025-2026 оны хавар  

**Хичээл заасан багш:** Б.ГҮНДСАМБУУ /F.CS15/  
**Лабораторийн ажил гүйцэтгэсэн:** Оюутан - Ц.Цэндсүрэн /B242270128/  

<p align="center">
 Улаанбаатар хот  
</p>
---

### Төслийг ажиллуулах

#### mvn test => [INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0 => [INFO] BUILD SUCCESS

<p align="center">
  <img src="lab12-starter\image\result.png" alt="result" width="full"/>
</p>

#### mvn test -Dtest=BankAccountTest => Expected: Tests run: 9, Failures: 0, Errors: 0

<p align="center">
  <img src="lab12-starter\image\result1.png" alt="result1" width="full"/>
</p>

#### mvn test -Dtest=UserRepositoryTest => Tests run: 6, Failures: 0

<p align="center">
  <img src="lab12-starter\image\result2.png" alt="result2" width="full"/>
</p>

#### mvn test -Dtest=FileConfigLoaderTest => Tests run: 3, Failures: 0

<p align="center">
  <img src="lab12-starter\image\result3.png" alt="result3" width="full"/>
</p>

#### mvn test -Dtest=RetryExecutorTest => Tests run: 5, Failures: 0

<p align="center">
  <img src="lab12-starter\image\result4.png" alt="result4" width="full"/>
</p>

#### mvn test -Dtest=SimpleCircuitBreakerTest => Tests run: 7, Failures: 0

<p align="center">
  <img src="lab12-starter\image\result5.png" alt="result5" width="full"/>
</p>

### Бонус онооны даалгавар: RetryExecutor + SimpleCircuitBreaker-ыг хослуулсан 'ResilientClient' ангийг жижиг fault-injection тесттэй хамт нэмсэн.
#### mvn test -Dtest=ResilientClientTest => Tests run: 6, Failures: 0, Errors: 0, Skipped: 0

<p align="center">
  <img src="lab12-starter\image\bonus.png" alt="bonus" width="full"/>
</p>

---

✅ **ТАЙЛАН ДУУСАВ!**

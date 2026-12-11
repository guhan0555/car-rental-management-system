# Upload to GitHub (step by step)

1. On github.com click **New repository**. Name: `car-rental-management-system`.
   Leave it **empty** (no README, no .gitignore).
2. Open a terminal inside this project folder and run:

```bash
git init
git add .
git commit -m "chore: initialize Spring Boot car rental project"
git branch -M main
git remote add origin https://github.com/<your-username>/car-rental-management-system.git
git push -u origin main
```

## Tip: make the history look like real work
Instead of one big commit, commit in phases and push after each one:

```bash
git init && git branch -M main
git add pom.xml .gitignore src/main/resources src/main/java/com/carrental/CarRentalApplication.java
git commit -m "chore: initialize Spring Boot project with dependencies"

git add src/main/java/com/carrental/model
git commit -m "feat: add enums and JPA entities"

git add src/main/java/com/carrental/repository
git commit -m "feat: add repositories with overlap and availability queries"

git add src/main/java/com/carrental/dto src/main/java/com/carrental/exception
git commit -m "feat: add DTOs and global exception handling"

git add src/main/java/com/carrental/service
git commit -m "feat: add pricing engine, booking logic and maintenance scheduler"

git add src/main/java/com/carrental/security src/main/java/com/carrental/config
git commit -m "feat: add JWT security and role-based access"

git add src/main/java/com/carrental/controller
git commit -m "feat: add REST controllers"

git add src/test
git commit -m "test: add unit tests for pricing and booking rules"

git add README.md API_SAMPLES.md UPLOAD_TO_GITHUB.md
git commit -m "docs: add README and API samples"

git remote add origin https://github.com/<your-username>/car-rental-management-system.git
git push -u origin main
```
(For a more natural look, spread these commits over several days: run one or two per day.)

## After uploading
- Add a repo description and topics: `java`, `spring-boot`, `jwt`, `mysql`, `rest-api`, `car-rental`.
- Add screenshots to the README (Swagger UI, Postman, green test run).
- Pin the repository on your GitHub profile and link it on your resume.
- Never commit real passwords. Use the DB_PASSWORD and JWT_SECRET environment variables.

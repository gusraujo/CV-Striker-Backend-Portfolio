# CV Striker · Backend

API de uma plataforma de análise de currículos. O repositório demonstra comparação entre currículo e vaga, pontuação ATS, análise semântica e gerenciamento de versões de currículos.

## Código

- **Domínio** em `src/main/java/com/gusgraujo/atsoptimizer/domain` com modelos e regras.
- **Aplicação** com casos de uso e portas para persistência, análise e integrações.
- **Infraestrutura** com API REST em Spring Boot, autenticação JWT, PostgreSQL e migrações Flyway.
- **Testes** em `src/test`.

## Executar localmente

Requer Java 21, Maven e Docker Compose. No PowerShell, gere valores locais independentes e inicie o banco e a API.

```powershell
$env:DB_PASSWORD = [guid]::NewGuid().ToString('N')
$env:AUTH_JWT_SECRET = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$env:TURNSTILE_ENABLED = 'false'
docker compose up -d --wait
mvn spring-boot:run
```

A API escuta em `127.0.0.1:8080`. Verifique `/actuator/health` e execute os testes com `mvn test`. O cadastro com confirmação de e-mail e os fluxos com IA exigem configuração local dos respectivos serviços. A avaliação usa embeddings locais por padrão. Para habilitar as demais integrações, consulte as variáveis em `src/main/resources/application.yml` e use projetos e credenciais próprios de teste.

O [frontend de portfólio](https://github.com/gusraujo/CV-Striker-FE-Portfolio) inclui a interface web. Esta edição é destinada a execução local e demonstração.

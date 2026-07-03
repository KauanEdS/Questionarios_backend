# Questionarios Online API

Backend Spring Boot para professores criarem questionarios, enviarem links temporarios por email/log, alunos responderem uma vez por token e o sistema corrigir automaticamente.

## Integrantes

- Kauan Eduardo da Silveira
- Patrick Nunes Costa

## Tecnologias

- Java 17+
- Spring Boot
- Spring Data JPA
- MySQL
- Spring Security com JWT
- Swagger/OpenAPI 3
- Spring HATEOAS
- Bean Validation

## Como rodar

0. Crie seus arquivos locais de configuracao a partir dos exemplos:

```powershell
Copy-Item .env.example .env
Copy-Item src/main/resources/application.example.properties src/main/resources/application.properties
```

1. Suba o MySQL local:

```powershell
docker compose up -d
```

2. Rode a aplicacao:

```powershell
.\mvnw.cmd spring-boot:run
```

3. Acesse o Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Para testar sem Maven instalado, use sempre o Maven Wrapper: `.\mvnw.cmd`.

## Configuracao

As variaveis principais ficam em `src/main/resources/application.properties`.

```properties
DB_URL=jdbc:mysql://localhost:3306/questionarios_online?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=changeme
JWT_SECRET=troque-por-uma-chave-local-com-pelo-menos-32-caracteres
JWT_EXPIRATION_MINUTES=120
FRONTEND_BASE_URL=http://localhost:8080/questionarios/acesso
```

Email real e opcional. Se `EMAIL_HOST` e `EMAIL_USERNAME` nao forem configurados, o link do questionario sera registrado no console/log.

## Ordem recomendada para testar

1. `POST /professores` para cadastrar professor.
2. `POST /auth/login` para obter o JWT.
3. Usar `Authorization: Bearer <token>` nos endpoints protegidos.
4. `POST /alunos` para cadastrar aluno.
5. `POST /questionarios` para criar questionario com perguntas e alternativas.
6. `POST /questionarios/{id}/enviar/{alunoId}` para gerar token temporario e link.
7. `GET /questionarios/acesso/{token}` para validar e visualizar o questionario sem respostas corretas.
8. `POST /questionarios/responder/{token}` para enviar respostas.
9. `GET /resultados/{token}` para ver nota, acertos, erros e aproveitamento.
10. `GET /respostas/{token}` para ver respostas enviadas.
11. `GET /estatisticas/{token}` para o aluno visualizar estatisticas por pergunta.
12. `GET /questionarios/{id}/estatisticas` para o professor visualizar estatisticas por questionario.

## Exemplos JSON

### Cadastro de professor

```json
{
  "nome": "Professor Exemplo",
  "email": "professor@example.com",
  "senha": "senha-exemplo"
}
```

### Login

```json
{
  "email": "professor@example.com",
  "senha": "senha-exemplo"
}
```

### Cadastro de aluno

```json
{
  "nome": "Aluno Exemplo",
  "email": "aluno@example.com",
  "matricula": "2026001"
}
```

### Cadastro de questionario

```json
{
  "titulo": "Questionario de Backend",
  "descricao": "Avaliacao sobre Spring Boot",
  "tempoValidadeTokenEmMinutos": 60,
  "perguntas": [
    {
      "enunciado": "Qual anotacao cria um controller REST no Spring?",
      "tipo": "OBJETIVA",
      "pontuacao": 5,
      "alternativas": [
        { "texto": "@RestController", "correta": true },
        { "texto": "@Entity", "correta": false },
        { "texto": "@Repository", "correta": false }
      ]
    },
    {
      "enunciado": "Qual dependencia facilita persistencia com JPA?",
      "tipo": "OBJETIVA",
      "pontuacao": 5,
      "alternativas": [
        { "texto": "spring-boot-starter-web", "correta": false },
        { "texto": "spring-boot-starter-data-jpa", "correta": true },
        { "texto": "spring-boot-starter-mail", "correta": false }
      ]
    }
  ]
}
```

### Responder questionario

```json
{
  "respostas": [
    { "perguntaId": 1, "alternativaId": 1 },
    { "perguntaId": 2, "alternativaId": 5 }
  ]
}
```

## Verificacao

```powershell
.\mvnw.cmd test
```

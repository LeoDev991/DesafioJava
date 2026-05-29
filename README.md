# Smart Budget Assistant

Smart Budget Assistant e uma API backend em Java para controle financeiro pessoal com recursos de IA. O projeto combina uma API REST tradicional para transacoes com Spring AI e OpenAI para interpretar linguagem natural, acionar ferramentas, transcrever audio, gerar voz e produzir insights financeiros.

## Arquitetura

A aplicacao segue uma arquitetura em camadas:

- `controller`: endpoints REST e contratos HTTP.
- `service`: regras de negocio e orquestracao.
- `ai`: prompts, tool calling, parsing estruturado e historico de interacoes.
- `transcription` e `voice`: recursos de audio com OpenAI.
- `repository`: persistencia com Spring Data JPA.
- `entity`: modelo relacional.
- `dto`: contratos de entrada e saida.
- `exception`: tratamento global de erros.
- `config`: configuracoes transversais.

## Tecnologias

- Java 21
- Spring Boot 3.5
- Spring AI 1.1
- OpenAI API
- PostgreSQL
- Spring Data JPA
- Flyway
- Maven
- Docker e Docker Compose
- Lombok
- Spring Validation
- Swagger/OpenAPI
- Logging estruturado em JSON
- Actuator

## Recursos

- CRUD completo de transacoes.
- Resumo mensal por receitas, despesas, saldo e categorias.
- Interpretacao de frases como "Gastei 50 reais no mercado hoje".
- Tool calling com ferramentas financeiras reais.
- Transcricao de audio via upload multipart.
- Sintese de voz com arquivo temporario e endpoint de download.
- Historico de interacoes de IA e audio.
- Configuracao por variaveis de ambiente.

## Variaveis de ambiente

| Variavel | Descricao | Padrao local |
| --- | --- | --- |
| `OPENAI_API_KEY` | Chave da OpenAI | vazio |
| `DB_URL` | JDBC URL do PostgreSQL | `jdbc:postgresql://localhost:5432/smart_budget` |
| `DB_USERNAME` | Usuario do banco | `smart_budget` |
| `DB_PASSWORD` | Senha do banco | `smart_budget` |
| `OPENAI_CHAT_MODEL` | Modelo de chat | `gpt-4o-mini` |
| `OPENAI_TRANSCRIPTION_MODEL` | Modelo de transcricao | `gpt-4o-mini-transcribe` |
| `OPENAI_TTS_MODEL` | Modelo de voz | `gpt-4o-mini-tts` |
| `OPENAI_TTS_VOICE` | Voz usada no TTS | `alloy` |

## Como executar

```bash
export OPENAI_API_KEY=<sua-chave-openai>
docker compose up --build
```

A API ficara disponivel em:

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

## Exemplos

Criar uma transacao manual:

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "EXPENSE",
    "category": "Mercado",
    "description": "Compra semanal",
    "amount": 185.70,
    "occurredOn": "2026-05-29"
  }'
```

Interpretar uma frase:

```bash
curl -X POST http://localhost:8080/assistant/parse-transaction \
  -H "Content-Type: application/json" \
  -d '{"message": "Gastei 50 reais no mercado hoje"}'
```

Resposta esperada:

```json
{
  "amount": 50.00,
  "category": "Mercado",
  "type": "EXPENSE",
  "description": "Gasto no mercado",
  "occurredOn": "2026-05-29"
}
```

Conversar com tool calling:

```bash
curl -X POST http://localhost:8080/assistant/chat \
  -H "Content-Type: application/json" \
  -d '{
    "conversationId": "demo",
    "message": "Registre que paguei 120 reais de gasolina hoje"
  }'
```

Resumo mensal:

```bash
curl "http://localhost:8080/transactions/month-summary?month=2026-05"
```

Transcrever audio:

```bash
curl -X POST http://localhost:8080/assistant/audio/transcribe \
  -F "file=@audio.mp3"
```

Gerar voz:

```bash
curl -X POST http://localhost:8080/assistant/audio/speech \
  -H "Content-Type: application/json" \
  -d '{"text": "Seu maior gasto do mes foi mercado."}'
```

## Tool Calling

O assistente expoe ferramentas via `@Tool`:

- `salvarTransacao`
- `listarGastosMes`
- `resumoFinanceiro`
- `buscarMaiorDespesa`

O modelo decide quando aciona-las durante `POST /assistant/chat`. As ferramentas usam a mesma camada de servico da API REST, evitando duplicacao de regra de negocio.

## Roadmap

- Autenticacao JWT e isolamento por usuario.
- Rate limiting por chave de API ou usuario.
- Cache para resumos mensais.
- Testes de integracao com Testcontainers.
- Metricas de uso da IA por endpoint.
- Memoria conversacional persistente por usuario.
- Exportacao CSV/Excel.

## Decisoes de projeto

- Flyway e `ddl-auto=validate` para manter o schema explicito.
- Records para DTOs imutaveis.
- Entidades separadas de contratos REST.
- Logs estruturados para facilitar observabilidade em containers.
- Variaveis de ambiente para todos os segredos e configuracoes sensiveis.

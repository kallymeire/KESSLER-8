# Política de Segurança

## Versões suportadas

| Versão | Suporte |
| :--- | :--- |
| 1.0.x | ✅ |

## Reportando uma vulnerabilidade

**Não abra uma issue pública** para falhas de segurança (por exemplo, uma entrada maliciosa que obtém `ALLOW`).

Use o recurso **"Report a vulnerability"** da aba *Security* do repositório (GitHub *private vulnerability reporting*) ou contate a mantenedora pelo perfil [github.com/kallymeire](https://github.com/kallymeire).

Inclua: tipo de ação, *payload* mínimo, veredito obtido × esperado e versão. Procuramos responder em até 7 dias.

## Escopo

* **Dentro do escopo:** *bypass* da guarda (`DENY`/`REQUIRE_APPROVAL` → `ALLOW`), exceções não tratadas, ReDoS, divergência entre a porta JavaScript e o núcleo Java.
* **Fora do escopo:** ausência de autenticação na API (limitação documentada), segurança do executor externo, vulnerabilidades de dependências sem *exploit* demonstrado no projeto.

Veja também o [modelo de ameaças](docs/THREAT_MODEL.md).

# Escopo candidato da V2 — Controle parental e sincronização

**Status:** direção futura; não faz parte do MVP e não autoriza desenvolver backend agora.

## Objetivo

Permitir que um responsável configure e acompanhe a mesada em seu aparelho e que a criança registre tarefas em outro aparelho, mantendo continuidade quando um dos aparelhos estiver temporariamente offline.

## Capacidades candidatas

- Conta ou identidade de responsável e criação de um espaço familiar.
- Pareamento do aparelho da criança com o responsável usando código temporário ou QR de uso único.
- Tarefas e teto configurados pelo responsável e publicados para o aparelho da criança.
- Criança marca ocorrência como concluída; o responsável aprova, rejeita ou pede correção, com motivo opcional simples.
- Estado da tarefa visível para ambos: disponível, enviada, aprovada, rejeitada ou não feita.
- Ciclos semanais/mensais, total acumulado, pagamento Pendente/Pago e histórico sincronizados.
- Revogar aparelho perdido, desconectar família e solicitar exclusão dos dados.
- Funcionamento offline com fila de alterações e sincronização posterior.

## Regras candidatas

- O teto continua sendo validado no aparelho e no servidor; o servidor é autoridade para o estado sincronizado compartilhado.
- A ocorrência deve possuir identificador idempotente para impedir crédito duplicado após retries.
- A configuração da tarefa tem versão/vigência. Edições afetam ocorrências futuras; valores já aprovados/registrados permanecem preservados.
- Aprovação depois do fechamento não muda silenciosamente um ciclo pago ou fechado. A política de exceção deve ser escolhida antes de implementação.
- Pagamento é registro manual e não move dinheiro.
- Conflitos de configuração devem ser mostrados ao responsável; não sobrescrever silenciosamente teto, preço ou calendário.

## Privacidade e segurança

- A criança não precisa de endereço de e-mail, nome legal, telefone, localização ou perfil público.
- O responsável controla o vínculo, permissões, revogação e exclusão.
- Tokens de pareamento expiram e só podem ser usados uma vez.
- Endpoints autorizam cada leitura/escrita pelo vínculo familiar, não apenas por ID informado pelo cliente.
- Excluir dados da família deve remover dados ativos e documentar retenção de backups/logs.
- Fazer avaliação de requisitos legais de privacidade infantil e consentimento antes de beta público.

## Decisões ainda abertas

1. O responsável aprova toda tarefa ou pode habilitar aprovação por tipo de tarefa?
2. O que fazer quando a criança marca a tarefa no aparelho offline depois do fechamento do ciclo?
3. Aprovação retroativa cria ajuste no próximo ciclo ou exige reabrir o anterior?
4. Qual método de acesso para o responsável e qual experiência simplificada para a criança?
5. Como recuperar o acesso se o responsável perder seu aparelho?
6. Qual a política de retenção e exclusão de histórico e backup?
7. A sincronização terá custo/limite por família? Como avisar antes de excedê-lo?

## Possível arquitetura, sujeita a revisão

Avaliar API de Worker + banco relacional D1 e sincronização local-first. R2 só se backups/exportações em arquivo forem um requisito. Comparar com alternativas de backend e validar autenticação, políticas de privacidade, custos e operabilidade antes de selecionar fornecedor.

## Critérios de aceite a detalhar depois

- Parear e revogar um dispositivo sem compartilhar credenciais da criança.
- Alterar teto/tarefas no responsável e refletir a versão no aparelho da criança.
- Registrar tarefas offline e sincronizar sem duplicação após reconexão.
- Mostrar claramente tarefa esperando aprovação, rejeição e motivo.
- Resolver conflito de edição e tarefa atrasada sem alterar silenciosamente ciclos fechados.
- Excluir a família e confirmar quais cópias foram removidas.

## Fora desta proposta

Pagamentos digitais, cartão, conta bancária, ranking público, publicidade, chat, localização, biometria, múltiplas famílias no perfil da criança ou publicação em loja sem revisão de privacidade.

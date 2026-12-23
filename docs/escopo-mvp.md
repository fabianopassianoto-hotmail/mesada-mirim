# Escopo do MVP — Mesada Mirim

## Visão geral
App Android de educação financeira para uma criança a partir de 6 anos. A criança acompanha tarefas do dia a dia, marca cada ocorrência como feita e vê o valor acumulado como referência para a mesada. O app não movimenta dinheiro.

## Público, plataforma e princípios
- Android; português do Brasil; moeda BRL, exibida como R$ com duas casas decimais.
- Um aparelho independente usado pela criança. O responsável configura o app nesse mesmo aparelho.
- Visual infantil, alegre e simples, com textos curtos, ícones acompanhados de rótulos, bom contraste e alvos de toque grandes.
- Funciona offline; dados armazenados localmente; sem conta, backend, sincronização ou envio de dados.

## Configuração inicial
Permitir configurar apelido da criança (opcional), teto financeiro por ciclo, periodicidade semanal ou mensal, data inicial e tarefas. O ciclo semanal deve permitir escolher o dia de início da semana. O ciclo mensal usa o mês civil (primeiro ao último dia).

## Tarefas
Cada tarefa tem nome, ícone/emoji de uma seleção interna, valor em reais maior que zero, recorrência e estado ativa/inativa. Recorrências: diária, dias da semana selecionados, semanal em dia escolhido ou avulsa. O responsável pode adicionar, editar, inativar e excluir. Preservar ocorrências e ciclos antigos; para tarefas com histórico, preferir inativação a apagar registros.

## Teto e cálculo
Valores são fixos em reais, não pontos. Antes de salvar ou editar tarefa, calcular o máximo que poderia ser ganho no ciclo com as ocorrências previstas de todas as tarefas ativas. Recusar a alteração se esse máximo exceder o teto. Mostrar teto, total máximo alocado, saldo não alocado e valor acumulado. Exemplo: teto semanal R$ 20,00; máximo configurado R$ 18,00; mostrar R$ 2,00 ainda disponíveis. Use centavos inteiros para cálculos monetários.

Alteração no meio do ciclo afeta apenas ocorrências futuras. Cada ocorrência concluída conserva o valor vigente quando foi marcada. Na edição, validar o acumulado preservado mais o máximo possível das ocorrências futuras; bloquear se superar o teto e explicar o motivo.

## Uso pela criança
Tela principal mostra período/data final, progresso do total acumulado em relação ao teto e as tarefas previstas para o dia com ícone, valor e estado. A criança marca como feita; a marcação conta imediatamente sem aprovação. Toques repetidos não podem duplicar crédito. Permitir desfazer marcação durante o ciclo atual, recalculando o total; ciclos fechados não podem ser alterados por essa ação. Mostrar tarefas futuras e resumo simples do ciclo.

## Fechamento e pagamento
No fim do ciclo, tarefas não marcadas contam como não feitas e geram R$ 0,00. Fechar o ciclo preserva o total acumulado e cria um novo ciclo com tarefas recorrentes conforme sua agenda; tarefas avulsas não se repetem. O fechamento deve ser detectado ao abrir o app após a virada, inclusive se o aparelho estava desligado; não depender de execução contínua em segundo plano. O novo ciclo começa com acumulado zero.

Cada ciclo fechado inicia com estado Pendente. O responsável pode alternar manualmente entre Pendente e Pago; não há integração financeira, prazo ou estado Vencido. Valores pendentes de ciclos anteriores ficam separados e não se somam ao ciclo novo. Manter histórico de período, total e estado. “Zerar” não apaga histórico.

## Persistência e privacidade
Persistir configurações, tarefas, ciclos, ocorrências e pagamento num banco local estruturado. Dados e marcações confirmadas sobrevivem a fechar/reabrir o app e a encerramento inesperado. Sem internet, login, analytics ou serviços externos. Exportar/importar backup, sincronização e migração entre aparelhos ficam fora do MVP; estruturar o modelo para permitir isso futuramente.

## Fora do MVP / V2
- Aparelho controlador do responsável e aparelho da criança.
- Aprovação/rejeição das tarefas pelo responsável.
- Backup/exportação/importação e sincronização.
- Metas de economia, cofrinho, objetivos, recompensas e gamificação extra.
- Notificações configuráveis e múltiplos perfis/crianças.
- Publicação na Play Store; inicialmente preparar APK instalável para validação.

## Regras essenciais
1. Uma ocorrência pode gerar crédito no máximo uma vez.
2. Só tarefas marcadas como feitas entram no acumulado.
3. Tarefas não marcadas no fechamento valem zero.
4. O acumulado nunca excede o teto e a configuração deve impedir que o máximo possível exceda o teto.
5. Alterações preservam valores de ocorrências já concluídas e afetam somente ocorrências futuras.
6. Ciclos encerrados preservam total e pagamento; o novo ciclo começa em zero.
7. Saldo pendente antigo não migra para o ciclo novo.
8. Cálculos monetários usam centavos inteiros.

## Critérios de aceitação
- Configurar ciclos semanal/mensal, data inicial, teto e tarefas sem internet.
- Ver tarefas e valores no dia apropriado; marcar/desmarcar sem crédito duplicado.
- Bloquear configuração que ultrapasse o teto e mostrar o motivo; mostrar valor não alocado se abaixo.
- Alterar tarefa sem reescrever ocorrências concluídas.
- Ao fechar ciclo, ignorar tarefas não feitas, preservar histórico, iniciar novo período e permitir marcar o anterior Pago/Pendente.
- Manter dados consistentes ao reiniciar; interface legível e operável em diferentes telas Android.

## Orientação técnica para o Nemotron
Antes de codificar, propor stack Android e arquitetura offline-first; usar banco local transacional (por exemplo SQLite), separando UI, regras de negócio e persistência. Propor modelo de dados, fluxos de tela e plano incremental. Cobrir com testes as regras monetárias, teto, recorrências, datas semanais/mensais, edição no ciclo e fechamento. Não criar backend nem incluir funcionalidades marcadas como V2 no MVP. Aponte dúvidas antes de implementar.

## GitHub
Repositório público: https://github.com/fabianopassianoto-hotmail/mesada-mirim
Este documento: docs/escopo-mvp.md
Diretório de trabalho local sugerido: D:\NDS\Odoo\mesada-mirim
Não incluir credenciais ou dados reais de crianças no repositório.

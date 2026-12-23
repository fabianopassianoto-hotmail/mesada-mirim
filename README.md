# Mesada Mirim

Aplicativo Android nativo e offline para a criança acompanhar tarefas e aprender sobre mesada. O dinheiro nunca é movimentado pelo aplicativo.

## MVP implementado

- Armazenamento local em SQLite, sem login, rede ou serviços externos.
- Ciclos semanais ou mensais, teto em reais e resumo do valor feito.
- Tarefas diárias, semanais, em dias da semana escolhidos ou avulsas com data.
- Validação que bloqueia a configuração quando as tarefas passam do teto.
- Marcação/desmarcação imediata, edição futura das tarefas e desativação sem apagar marcações existentes.
- Fechamento do ciclo ao abrir o app depois da data final; histórico com estado Pago/Pendente.
- Ícone adaptativo de foguete com uma pequena nota verde, alinhado ao tema espacial.

## Ambiente de desenvolvimento

O projeto usa Android Gradle Plugin 8.13.2, Gradle 8.13, JDK 21 e Android SDK 36. Neste computador, o Android Studio está em `D:\DevTools\Android\studio\android-studio\bin\studio64.exe`, o JDK está em `D:\DevTools\Android\jdk21` e o SDK está em `D:\DevTools\Android\Sdk`.

No Android Studio, abra esta pasta como projeto e confirme o caminho do SDK em **Settings > Languages & Frameworks > Android SDK**. Em **Settings > Build, Execution, Deployment > Build Tools > Gradle**, selecione o JDK 21 instalado em D:. Para gerar o APK de depuração pelo PowerShell:

```powershell
.\scripts\build-apk.ps1
```

O APK de depuração fica em `app\build\outputs\apk\debug\app-debug.apk`.

## Documentação de escopo

- [Escopo funcional do MVP](docs/escopo-mvp.md)

## Observações do MVP

- Os valores usam centavos inteiros no banco.
- Uma tarefa avulsa precisa ocorrer entre hoje e o fim do ciclo atual.
- O estado de pagamento é alterado pelo responsável no histórico.
- Backup, sincronização e aprovação parental ficam para uma versão futura.

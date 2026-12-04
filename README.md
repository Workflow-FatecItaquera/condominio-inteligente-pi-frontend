# Lume · Condomínio Inteligente

**Grupo:** Workflow<br>
**Repositório (Front):** [condominio-inteligente-pi-frontend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend) <br>
**Repositório (Back):** [condominio-inteligente-pi-backend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-backend)

Aplicativo do Lume para Android, Desktop e Web, em Kotlin Multiplatform e Compose Multiplatform.

## Requisitos

- JDK 21 (o Gradle pode baixá-lo)
- Android SDK, para a versão Android
- Backend do Lume em execução

## Executar

Desktop:

```powershell
.\gradlew.bat :desktopApp:run
```

Web, em `http://localhost:8081`:

```powershell
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
```

Para navegadores sem Wasm, use `:webApp:jsBrowserDevelopmentRun`.

Android: abra a pasta no Android Studio e execute `androidApp`, ou, com um emulador aberto:

```powershell
.\gradlew.bat :androidApp:installDebug
```

Testes:

```powershell
.\gradlew.bat :shared:jvmTest
```

## Endereço da API

Fica em `shared/src/commonMain/kotlin/org/example/condominio/data/remote/ApiConfig.kt`. Desktop e Web usam `http://localhost:8080`; o emulador Android usa `http://10.0.2.2:8080`. Em um aparelho físico, informe o IP do computador na rede local na `MainActivity`.

## Sessão

O aplicativo guarda somente o token e o condomínio em uso, nunca a senha: na Web até a aba ser fechada; no Desktop e no Android até **Sair**.

## Equipamento do protótipo

A portaria acompanha as movimentações na central de portaria e pode pedir a abertura, que no protótipo só acende o LED que representa a trava. A câmera exibida é demonstrativa. O síndico ativa e renomeia equipamentos em **Equipamentos**, onde aparece o identificador (a constante `ID_DISPOSITIVO` do firmware). A configuração do MQTT fica somente no backend.

## Equipe de desenvolvimento

Projeto desenvolvido pelo grupo **Workflow**:

- **Kevyn Cavalcanti** — [@Kevyn-Cavalcanti](https://github.com/Kevyn-Cavalcanti) — Usuário, Condomínio e Apartamento.
- **Trinitydevs** — [@trinitydevs](https://github.com/trinitydevs) — Visitante, Reserva e Área Comum.
- **Pedro Fink** — [@finkDev](https://github.com/finkDev) — Pagamento Registrado, Cobrança Condominial e Despesa.
- **Lucas Retanero** — [@Lucas-Retanero](https://github.com/Lucas-Retanero) — Ocorrência, Encomenda e criação inicial do repositório frontend.

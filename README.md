# Projeto Integrador Final: Lume · Frontend

**Grupo:** Workflow<br>
**Repositório (Front):** [condominio-inteligente-pi-frontend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend) <br>
**Repositório (Back):** [condominio-inteligente-pi-backend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-backend)

**Aplicação multiplataforma** do Lume, para Android, Desktop e Web: gestão condominial gratuita com automação modular (**Lume Access**). Uma mesma conta pode participar de vários condomínios, como morador, porteiro ou síndico em cada um. O aplicativo consome a API do projeto para cuidar de apartamentos, visitantes e visitas, reservas, áreas comuns, encomendas, ocorrências, cobranças, pagamentos, despesas e da central de portaria.

<br>

## **Tecnologias:**

##### Linguagem
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=Kotlin&logoColor=white)

##### Framework e ecossistema
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-7F52FF?style=for-the-badge&logo=Kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white)

##### Plataformas
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Desktop](https://img.shields.io/badge/Desktop-JVM-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Web](https://img.shields.io/badge/Web-JavaScript_%26_Wasm-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)

##### Build
![Gradle](https://img.shields.io/badge/Gradle-002E38?style=for-the-badge&logo=Gradle&logoColor=white)

<br>

## Funcionalidades

- Site público, cadastro de conta e primeiro acesso: entrar em um condomínio (com aprovação do síndico) ou cadastrar um novo.
- Várias participações por conta, com **Trocar condomínio** a qualquer momento.
- **Morador:** visitantes e visitas, reservas de áreas comuns, encomendas, ocorrências e cobranças.
- **Porteiro:** encomendas, visitas do dia e a tela **Controle de acesso** (central de portaria).
- **Síndico:** aprovações, membros, apartamentos, áreas comuns, reservas, ocorrências, finanças e equipamentos.
- Cadastros (CRUD) com os botões **Gravar** e **Limpar Campos**, listagem em cartões, edição e exclusão.
- Fotografias de usuário, condomínio, área comum e visitante (JPEG ou PNG, até 10 MB).

### Controle de acesso

A central de portaria lista os equipamentos do condomínio, a última movimentação recebida por MQTT e o histórico, mostra a imagem da câmera (uma fotografia demonstrativa, guardada no aplicativo) ao lado das fotos dos visitantes esperados no dia para comparação visual feita pelo porteiro, registra a entrada em **Autorizar entrada** e envia o comando ao equipamento em **Abrir portão**. Não há reconhecimento facial, e o envio do comando não confirma a abertura física.

<br>

## Arquitetura do projeto

### Frontend

O frontend utiliza Kotlin Multiplatform e Compose Multiplatform para compartilhar interface e lógica entre as plataformas. O projeto está dividido nos seguintes módulos e diretórios:

- **`shared/src/commonMain`** — código, componentes de interface, recursos e regras compartilhadas entre todas as plataformas.
- **`shared/src/androidMain`** — implementações específicas utilizadas pelo Android.
- **`shared/src/jvmMain`** — implementações específicas utilizadas pelo Desktop/JVM.
- **`shared/src/webMain`** — implementações específicas do navegador (JavaScript e Wasm).
- **`androidApp`** — ponto de entrada, manifesto, recursos e configurações do aplicativo Android.
- **`desktopApp`** — ponto de entrada e configurações do aplicativo Desktop.
- **`webApp`** — ponto de entrada, página HTML, estilos e configurações da aplicação Web.
- **`shared/src/commonTest`**, **`shared/src/androidHostTest`**, **`shared/src/jvmTest`** e **`shared/src/webTest`** — testes.
- **`gradle/libs.versions.toml`** — catálogo central de versões e dependências do projeto.

### Organização do código (shared/commonMain)

- `domain/model` — entidades (`@Serializable`).
- `data/remote` — `ApiClient` (Ktor), configuração da API e DTOs.
- `data/session` — sessão com o token JWT e o condomínio em uso.
- `data/repository` — um `RepositorioRemoto<Entidade>` por entidade.
- `presentation/viewmodel` — estado, validação e gravação dos formulários.
- `presentation/screens/<entidade>` — formulários e listagens de cada entidade.
- `presentation/portaria` — central de portaria.
- `presentation/components` e `presentation/imagem` — componentes compartilhados e seleção de fotografias.
- `portal` — site público, painéis de cada papel e conta.
- `navigation` — rotas do Navigation 3.

### Interfaces e mascote

A Web abre no site público. No celular a navegação fica embaixo; no desktop e em telas largas, na lateral, com **Localizar serviço**. No desktop, Alt + seta para a esquerda volta uma tela e F5 atualiza os dados. O desenho editável do mascote está em `design/Lume.svg`.

### Backend

O backend é desenvolvido em um [repositório separado](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-backend), utilizando Kotlin, Spring Boot, Spring Security, JWT, Spring Data JPA, MQTT e MariaDB/MySQL na Alwaysdata. Ele disponibiliza a API REST consumida pelas aplicações Android, Desktop e Web.

<br>

## Configuração da API

Os endereços ficam em `shared/src/commonMain/kotlin/org/example/condominio/data/remote/ApiConfig.kt`:

- Desktop e Web usam `http://localhost:8080`; o emulador Android usa `http://10.0.2.2:8080`, definido na `MainActivity`. Em um aparelho físico, informe ali o IP do computador na rede local.
- O cadastro usa `POST /auth/register` e o login `POST /auth/login`; o token JWT é enviado como Bearer nas chamadas a `/api/...`, junto com o condomínio em uso (`X-Condominio`).

O aplicativo guarda somente o token e o condomínio em uso, nunca a senha: na Web até a aba ser fechada; no Desktop e no Android até **Sair**.

<br>

## Instalação e execução

### Pré-requisitos:

- Ter uma cópia do repositório https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend.git ou o arquivo `Lume-frontend.zip` extraído.

```sh
git clone https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend.git
```

Além disso:

- **Backend do Lume em execução** em `http://localhost:8080`, ligado ao banco do projeto na Alwaysdata (veja o README do backend).
- Ter o **JDK 21** instalado ou permitir que o Gradle baixe o toolchain configurado no projeto.
- Ter o **Android SDK** (Android Studio) para a versão Android, com um emulador ou aparelho.
- Ter um navegador atualizado para a versão Web.

> Recomendável: utilizar Android Studio ou IntelliJ IDEA com suporte a Kotlin Multiplatform e Compose Multiplatform. Fora do Android Studio, informe o SDK em `local.properties` (`sdk.dir=...`) ou na variável `ANDROID_HOME`.

<br>

### Como rodar o frontend

Abra o PowerShell na raiz da pasta e siga as instruções da plataforma desejada.

#### Desktop

```sh
.\gradlew.bat :desktopApp:run
```

#### Web

```sh
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
```

O navegador abre em `http://localhost:8081`. Para navegadores sem WebAssembly, use `:webApp:jsBrowserDevelopmentRun`.

#### Android

1. Abra um emulador no Android Studio ou conecte um aparelho com a depuração USB habilitada.

2. Compile e instale:

```sh
.\gradlew.bat :androidApp:installDebug
```

3. Abra o aplicativo **Lume** no dispositivo. O APK também pode ser gerado com `.\gradlew.bat :androidApp:assembleDebug`.

<br>

## Como contribuir

### Como desenvolver:

1. Após abrir o repositório, crie uma nova branch a partir da branch principal. É nessa branch que você irá trabalhar na funcionalidade sob sua responsabilidade.

- PADRÃO: NOME/o-que-fez.
- Ex: `PEDRO/formulario-despesa`.

Utilize o comando:

```sh
git checkout -b SUA/branch
```

<br>

2. Antes de finalizar sua implementação, atualize sua branch com as mudanças mais recentes da branch principal:

```sh
git checkout main
git pull origin main
git checkout SUA/branch
git merge main
```

<br>

3. Faça o commit das suas alterações e envie a branch para o repositório remoto:

```sh
git add .
git commit -m "Comentário identificador"
git push origin SUA/branch
```

<br>

4. Quando a implementação estiver finalizada, abra um pull request para revisão da equipe.

<br>

### Como testar:

Os testes podem ser executados pela IDE ou por meio dos comandos Gradle abaixo.

**Testes Desktop:**

```sh
.\gradlew.bat :shared:jvmTest
```

Os 12 testes de integração (`*ContraBackendTest`) só chamam uma API quando `LUMEN_E2E_URL` e `LUMEN_E2E_SENHA` estão definidas; sem elas, são dados como aprovados sem verificar nada. Eles criam dados e, por isso, devem apontar somente para o servidor temporário de testes do backend (`.\gradlew.bat bootTestRun`, com `LUMEN_E2E_SENHA` e `LUMEN_DEV_MQTT=local`), nunca para o banco do projeto.

**Testes Android:**

```sh
.\gradlew.bat :shared:testAndroidHostTest
```

**Testes Web com Wasm:**

```sh
.\gradlew.bat :shared:wasmJsTest
```

**Testes Web com JavaScript:**

```sh
.\gradlew.bat :shared:jsTest
```

<br>

### Principais módulos

**Código compartilhado**

- `shared` — componentes visuais, recursos, modelos e lógica compartilhada.

**Aplicações por plataforma**

- `androidApp` — aplicação Android.
- `desktopApp` — aplicação Desktop/JVM.
- `webApp` — aplicação Web para JavaScript e WebAssembly.

> Cada aplicação utiliza o módulo `shared`, reduzindo a duplicação de código e mantendo uma experiência consistente entre as plataformas.

<br>

## Preparação para a entrega

Antes de compactar o frontend, execute:

```sh
.\gradlew.bat clean
```

Depois, confirme que não existe nenhuma pasta `build` dentro do projeto, principalmente a pasta `build` da raiz e a pasta `shared/build`.

Compacte a estrutura do frontend em um único arquivo chamado:

```text
Lume-frontend.zip
```

> A presença de qualquer pasta `build` no arquivo `.zip` pode invalidar a entrega, conforme as instruções da avaliação.

<br>

## FAQ

- Erro: `Cannot find a Java installation`: <br> • Verificar a instalação do JDK 21 ou permitir o download automático do toolchain pelo Gradle.

- Erro `SDK location not found`: <br> • Informar o Android SDK em `local.properties` ou em `ANDROID_HOME`.

- Erro ao sincronizar o Gradle no Android Studio: <br> • Conferir a conexão com a internet, o Android SDK instalado e executar novamente a sincronização do projeto.

- Emulador Android não aparece: <br> • Criar um dispositivo virtual no Device Manager ou conectar um aparelho com a depuração USB habilitada.

- Aplicação Web não abre: <br> • Verificar o endereço informado pelo Gradle no terminal e utilizar um navegador atualizado. Se necessário, executar a versão JavaScript em vez da versão Wasm.

- Aplicativo não conecta ao servidor: <br> • Verificar se a API está em execução, se o endereço configurado está correto (no emulador, `10.0.2.2`) e se a rede permite o acesso.

<br>

## Equipe de desenvolvimento

Projeto desenvolvido pelo grupo **Workflow**:

| Integrante | GitHub | Entidades e cadastros | Áreas de responsabilidade |
| --- | --- | --- | --- |
| **Kevyn Cavalcanti** | [@Kevyn-Cavalcanti](https://github.com/Kevyn-Cavalcanti) | Usuário, Condomínio e Apartamento | ESP32, firmware, MQTT, dispositivos, registro de movimentação e IoT |
| **Trinitydevs** | [@trinitydevs](https://github.com/trinitydevs) | Visitante, Reserva e Área Comum | Visitas, telas complementares, formulários, componentes visuais e interface |
| **Pedro Fink** | [@FinkDev](https://github.com/FinkDev) | Pagamento Registrado, Cobrança Condominial e Despesa | Integração front-back, Ktor, comunicação HTTP e tratamento de erros |
| **Lucas Retanero** | [@Lucas-Retanero](https://github.com/Lucas-Retanero) | Ocorrência, Encomenda e criação inicial do repositório frontend | Entidades de vínculo, multi-condomínio, autorização, arquitetura e identidade visual |

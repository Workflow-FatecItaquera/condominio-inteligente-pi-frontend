# Lume · Condomínio Inteligente

**Grupo:** Workflow<br>
**Repositório (Front):** [condominio-inteligente-pi-frontend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend) <br>
**Repositório (Back):** [condominio-inteligente-pi-backend](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-backend)

**Aplicação multiplataforma** para gestão de condomínios, desenvolvida para Android, Desktop e Web. O frontend permite que moradores e responsáveis pela administração utilizem, em diferentes plataformas, os recursos fornecidos pela API do projeto, como gestão de usuários, apartamentos, visitantes, reservas, áreas comuns, encomendas, ocorrências, cobranças, pagamentos e despesas.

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

## Arquitetura do projeto

### Frontend

O frontend utiliza Kotlin Multiplatform e Compose Multiplatform para compartilhar interface e lógica entre as plataformas. O projeto está dividido nos seguintes módulos e diretórios:

- **`shared/src/commonMain`** — código, componentes de interface, recursos e regras compartilhadas entre todas as plataformas.
- **`shared/src/androidMain`** — implementações específicas utilizadas pelo Android.
- **`shared/src/jvmMain`** — implementações específicas utilizadas pelo Desktop/JVM.
- **`shared/src/jsMain`** — implementações específicas utilizadas pelo navegador com JavaScript.
- **`shared/src/wasmJsMain`** — implementações específicas utilizadas pelo navegador com WebAssembly.
- **`androidApp`** — ponto de entrada, manifesto, recursos e configurações do aplicativo Android.
- **`desktopApp`** — ponto de entrada e configurações do aplicativo Desktop.
- **`webApp`** — ponto de entrada, página HTML, estilos e configurações da aplicação Web.
- **`shared/src/commonTest`** — testes da lógica compartilhada.
- **`shared/src/androidHostTest`**, **`shared/src/jvmTest`** e **`shared/src/webTest`** — testes específicos de cada plataforma.
- **`gradle/libs.versions.toml`** — catálogo central de versões e dependências do projeto.

### Backend

O backend é desenvolvido em um [repositório separado](https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-backend), utilizando Kotlin, Spring Boot, Spring Security, JWT, Spring Data JPA e MySQL. Ele disponibiliza a API REST consumida pelas aplicações Android, Desktop e Web.

<br>

## Configuração da API

Todos os endereços ficam em `shared/src/commonMain/kotlin/org/example/condominio/data/remote/ApiConfig.kt`:

- `baseUrl` — endereço do backend. Desktop e Web usam `http://localhost:8080`; o Android (emulador) usa `http://10.0.2.2:8080`, definido na `MainActivity`. Para aparelho físico, troque pelo IP do computador na rede local.
- O cadastro usa `POST /auth/register`. Após a criação, o cliente envia e-mail e senha a `POST /auth/login`, guarda o JWT em `SessaoAuth` e o envia como Bearer nas chamadas a `/api/...`.
- `CAMINHO_*` — rota REST de cada entidade (GET, POST, PUT e DELETE em `RepositorioRemoto<Entidade>`).

> Em desenvolvimento, a versão Web usa a porta 8081 e a API usa a 8080. O Spring Security permite CORS para as origens locais do frontend.

## Executar a demonstração

Na pasta do back-end, inicie o Spring com o perfil `demo`.

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=demo"
```

A API inicia em `http://localhost:8080`. O perfil cria um banco H2 local em `dados-demo`, o Residencial Aurora, uma área comum, uma cobrança e quatro contas. A conta de morador começa com vínculo aprovado no bloco A, apartamento 101. As senhas alteradas são preservadas nas próximas inicializações.

| Perfil | E-mail | Senha inicial |
|---|---|---|
| Morador | `morador@lume.test` | `LumeMorador!2026` |
| Porteiro | `porteiro@lume.test` | `LumePortaria!2026` |
| Síndico | `sindico@lume.test` | `LumeSindico!2026` |
| Administrador | `admin@lume.test` | `LumeAdmin!2026` |

Para acompanhar o primeiro acesso, cadastre outro morador, solicite o vínculo com a unidade e aprove o pedido em **Aprovações** na conta de síndico. Volte à conta do morador e atualize a situação. Para testar uma visita, autorize o visitante como morador, copie o código da credencial e use **Validar credencial** como porteiro. A saída fica na ficha do visitante.

### Interfaces e mascote

O Android usa navegação inferior e listas para toque. Em tablets largos, a navegação fica na lateral. A web abre no site público e mostra os registros em cartões. No desktop, a barra lateral tem busca por serviço e as listas amplas viram tabelas. No desktop, Alt + seta para a esquerda volta uma tela e F5 atualiza os dados do painel.

O SVG editável está em `design/Lume.svg`. Os braços, a cabeça, o corpo e os olhos ficam em camadas separadas. O Compose usa esses traçados para piscar, acenar, inclinar a cabeça e reagir ao foco no campo de senha. Depois de editar o vetor, execute `python design/exportar_lume.py` com Pillow instalado para atualizar as curvas e os ícones web, Android e desktop. Os recursos gerados estão incluídos no projeto.

A sessão obtém a identidade em `/api/usuarios/me`. O menu considera as permissões do perfil em uso. O morador escolhe a unidade no primeiro acesso, o síndico aprova vínculos e reservas, a portaria controla entradas e encomendas, e o administrador filtra os dados por condomínio. Agenda, histórico, notificações, finanças e disponibilidade vêm da API.

### Organização do código (shared/commonMain)

- `domain/model` — entidades (`@Serializable`).
- `data/remote` — `ApiClient` (Ktor), configuração da API e DTOs de autenticação.
- `data/session` — `SessaoAuth`, estado compartilhado com o token JWT.
- `data/repository` — um `RepositorioRemoto<Entidade>` por entidade.
- `presentation/viewmodel` — validação e gravação dos formulários e autenticação.
- `presentation/screens/<entidade>` — formulários específicos de cada entidade.
- `navigation` — destinos do Navigation 3, agenda, consulta, detalhes e abertura de formulários.
- `presentation/config` — permissões por serviço, catálogo da sessão e apresentação dos registros.

<br>

## Instalação e execução

### Pré-requisitos:

- Ter uma cópia do repositório https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend.git

```sh
git clone https://github.com/Workflow-FatecItaquera/condominio-inteligente-pi-frontend.git
```

Além disso:

- Ter o **JDK 21** instalado ou permitir que o Gradle baixe o toolchain configurado no projeto.
- Ter o **Android Studio** instalado com o Android SDK para executar a versão Android.
- Ter um emulador configurado ou um dispositivo Android conectado para testar o aplicativo mobile.
- Ter um navegador atualizado para executar a versão Web com Kotlin/Wasm.

> Recomendável: utilizar Android Studio ou IntelliJ IDEA com suporte a Kotlin Multiplatform e Compose Multiplatform.

<br>

### Como rodar o frontend

Abra o PowerShell na raiz da pasta clonada e siga as instruções da plataforma desejada.

#### Desktop

1. Execute o seguinte comando:

```sh
.\gradlew.bat :desktopApp:run
```

2. Aguarde a janela da aplicação abrir.

#### Web

1. Execute o seguinte comando:

```sh
.\gradlew.bat :webApp:jsBrowserDevelopmentRun
```

2. Aguarde o navegador abrir. O endereço local da aplicação também será informado no terminal.

#### Android

1. Abra um emulador no Android Studio ou conecte um dispositivo Android ao computador com a depuração USB habilitada.

2. Compile o APK usando o seguinte comando:

```sh
.\gradlew.bat :androidApp:assembleDebug
```

3. Instale o APK no emulador ou dispositivo conectado:

```sh
.\gradlew.bat :androidApp:installDebug
```

4. Procure o aplicativo recém-instalado no dispositivo e execute-o.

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
git checkout master
git pull origin master
git checkout SUA/branch
git merge master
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

**Testes Android:**

```sh
.\gradlew.bat :shared:testAndroidHostTest
```

**Testes Desktop:**

```sh
.\gradlew.bat :shared:jvmTest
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
Condominio-Inteligente-frontend.zip
```

> A presença de qualquer pasta `build` no arquivo `.zip` pode invalidar a entrega, conforme as instruções da avaliação.

<br>

## FAQ

- Erro: `Cannot find a Java installation`: <br> • Verificar a instalação do JDK 21 ou permitir o download automático do toolchain pelo Gradle.

- Erro ao sincronizar o Gradle no Android Studio: <br> • Conferir a conexão com a internet, o Android SDK instalado e executar novamente a sincronização do projeto.

- Emulador Android não aparece: <br> • Criar um dispositivo virtual no Device Manager ou conectar um aparelho com a depuração USB habilitada.

- Aplicação Web não abre: <br> • Verificar o endereço informado pelo Gradle no terminal e utilizar um navegador atualizado. Se necessário, executar a versão JavaScript em vez da versão Wasm.

- Frontend não consegue acessar o backend: <br> • Verificar se a API está em execução, se o endereço configurado está correto e se a plataforma permite o acesso à rede.

<br>

## Equipe de desenvolvimento

Projeto desenvolvido pelo grupo **Workflow**:

- **Kevyn Cavalcanti** — [@Kevyn-Cavalcanti](https://github.com/Kevyn-Cavalcanti) — Usuário, Condomínio e Apartamento.
- **Trinitydevs** — [@trinitydevs](https://github.com/trinitydevs) — Visitante, Reserva e Área Comum.
- **Pedro Fink** — [@finkDev](https://github.com/finkDev) — Pagamento Registrado, Cobrança Condominial e Despesa.
- **Lucas Retanero** — [@Lucas-Retanero](https://github.com/Lucas-Retanero) — Ocorrência, Encomenda e criação inicial do repositório frontend.

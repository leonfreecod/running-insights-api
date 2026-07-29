# Running Insights

Sistema web full stack para registro, acompanhamento e análise de treinos de corrida.

O Running Insights foi desenvolvido para centralizar informações como distância, duração, pace médio, frequência cardíaca, cadência, elevação e percepção de esforço, permitindo acompanhar a evolução dos treinos por meio de um dashboard responsivo.

O projeto percorre todo o ciclo de vida de uma aplicação: modelagem de dados, desenvolvimento de API REST, persistência, integração com frontend, containerização, infraestrutura Linux e publicação em produção com domínio próprio e HTTPS.

---

## Aplicação em produção

### [Acessar Running Insights](https://running.leofe.com.br)

### Repositórios

- [Backend — Java e Spring Boot](https://github.com/leonfreecod/running-insights-api)
- [Frontend — React e TypeScript](https://github.com/leonfreecod/running-insights-web)

---

## Problema que a aplicação resolve

Informações de treinos de corrida normalmente ficam distribuídas entre aplicativos, relógios esportivos, planilhas e anotações pessoais.

O Running Insights propõe uma interface centralizada para registrar e consultar os principais dados de cada treino, facilitando a visualização de volume, consistência, ritmo e desempenho ao longo do tempo.

---

## Principais funcionalidades

- Cadastro de treinos de corrida
- Consulta do histórico de treinos
- Atualização de registros
- Exclusão de treinos
- Cálculo automático do pace médio
- Ordenação dos treinos por data
- Dashboard com métricas consolidadas
- Volume total de quilômetros
- Maior distância registrada
- Pace médio ponderado
- Classificação visual do esforço percebido
- Persistência dos dados em PostgreSQL
- Validação dos dados recebidos pela API
- Documentação interativa com Swagger
- Configuração separada para desenvolvimento e produção

---

## Arquitetura da aplicação

O projeto utiliza uma arquitetura em camadas, separando responsabilidades entre interface, regras de negócio, persistência e infraestrutura.

```text
Usuário
   │
   ▼
Navegador
   │
   ▼
DNS — running.leofe.com.br
   │
   ▼
Nginx + HTTPS
   │
   ├──────────────► Frontend React
   │
   └──────────────► API Spring Boot
                          │
                          ▼
                    JPA / Hibernate
                          │
                          ▼
                 PostgreSQL em Docker
Responsabilidades

React e TypeScript

Responsáveis pela interface, formulários, dashboard, consumo da API e atualização dos dados exibidos ao usuário.

Nginx

Atua como servidor web e proxy reverso. Entrega os arquivos do frontend e encaminha as requisições da rota /api para o backend.

Spring Boot

Implementa os endpoints REST, valida os dados recebidos, executa as regras da aplicação e coordena o acesso ao banco.

JPA e Hibernate

Fazem o mapeamento entre objetos Java e registros do banco de dados.

PostgreSQL

Armazena os treinos e mantém os dados persistidos.

Flyway

Controla e versiona a estrutura do banco por meio de migrations SQL.

Fluxo de uma requisição

Ao cadastrar um treino:

O usuário preenche o formulário no frontend.
O React envia uma requisição para a API.
O Nginx recebe a requisição e a encaminha ao Spring Boot.
O backend valida e processa os dados.
O JPA/Hibernate transforma os objetos Java em operações SQL.
O PostgreSQL armazena o novo treino.
A API retorna o registro criado.
O frontend atualiza o dashboard e o histórico.
Tecnologias utilizadas
Backend
Java 21
Spring Boot 3.5.3
Spring Web
Spring Data JPA
Bean Validation
Hibernate
Lombok
Maven
Banco de dados
PostgreSQL 16
Flyway
Docker
Docker Compose
Documentação e testes
Springdoc OpenAPI
Swagger UI
Spring Boot Test
Frontend
React
TypeScript
Vite
HTML
CSS
Infraestrutura
Oracle Cloud
Ubuntu Server 24.04
Java 21
Docker Engine
Nginx
systemd
DNS
Certbot
Let's Encrypt
HTTPS
Modelo de dados

Cada treino possui os seguintes campos:

Campo	Descrição
id	Identificador único
workoutDate	Data do treino
title	Título ou descrição
distanceKm	Distância em quilômetros
durationSeconds	Duração total em segundos
averagePaceSecondsPerKm	Pace médio calculado pela API
averageHeartRate	Frequência cardíaca média
cadence	Cadência média
elevationGain	Ganho de elevação
trainingEffect	Efeito do treinamento
perceivedEffort	Esforço percebido de 1 a 10
createdAt	Data e hora de criação do registro
Endpoints da API

Base local:

http://localhost:8080/workouts
Método	Endpoint	Descrição
POST	/workouts	Cadastra um novo treino
GET	/workouts	Lista todos os treinos
GET	/workouts/{id}	Consulta um treino pelo ID
PUT	/workouts/{id}	Atualiza um treino existente
DELETE	/workouts/{id}	Exclui um treino
Exemplo de requisição
{
  "workoutDate": "2026-07-14",
  "title": "Rodagem leve em zona 2",
  "distanceKm": 10.0,
  "durationSeconds": 3000,
  "averageHeartRate": 145,
  "cadence": 178,
  "elevationGain": 60,
  "trainingEffect": 3.2,
  "perceivedEffort": 5
}

O pace médio não precisa ser enviado pelo frontend. Ele é calculado automaticamente pela API com base na distância e na duração.

Documentação Swagger

Com a API em execução, a documentação interativa pode ser acessada em:

http://localhost:8080/swagger-ui/index.html

A especificação OpenAPI fica disponível em:

http://localhost:8080/v3/api-docs
Como executar localmente
Pré-requisitos
Java 21
Docker
Docker Compose
Git
1. Clonar o repositório
git clone https://github.com/leonfreecod/running-insights-api.git
cd running-insights-api
2. Iniciar o PostgreSQL
docker compose up -d

O Docker Compose cria:

Banco: running_insights
Usuário: running
Porta: 5432

A senha configurada no arquivo Compose é destinada apenas ao ambiente local de desenvolvimento.

3. Executar a API

Linux ou macOS:

./mvnw spring-boot:run

Windows:

mvnw.cmd spring-boot:run

A API ficará disponível em:

http://localhost:8080
4. Encerrar o banco
docker compose down

Para remover também o volume e todos os dados locais:

docker compose down -v
Executar os testes
./mvnw test
Gerar o build do backend
./mvnw clean package

O JAR executável será criado em:

target/running-insights-api-0.0.1-SNAPSHOT.jar

Para executá-lo:

java -jar target/running-insights-api-0.0.1-SNAPSHOT.jar
Configuração por ambiente

O frontend utiliza uma variável de ambiente para definir o endereço da API.

Desenvolvimento
VITE_API_URL=http://localhost:8080/workouts
Produção
VITE_API_URL=/api/workouts

O backend também permite configurar a origem autorizada pelo CORS:

APP_CORS_ALLOWED_ORIGIN

Isso permite utilizar endereços diferentes em desenvolvimento e produção sem alterar o código-fonte.

Deploy em produção

A aplicação está publicada em uma VM Oracle Cloud com Ubuntu Server.

Estrutura utilizada
Internet
   │
   ▼
DNS — running.leofe.com.br
   │
   ▼
Nginx — portas 80 e 443
   │
   ├── Frontend React Build
   │
   └── API Spring Boot — porta interna 8081
                               │
                               ▼
                    PostgreSQL — Docker
Componentes do ambiente
Frontend servido pelo Nginx
Nginx atuando como proxy reverso
API executada como serviço systemd
PostgreSQL executado em container Docker
Banco exposto apenas em 127.0.0.1
API acessível apenas internamente pela porta 8081
Subdomínio configurado por DNS
Certificado TLS emitido pelo Let's Encrypt
Renovação automática configurada pelo Certbot
Redirecionamento de HTTP para HTTPS
Segurança da infraestrutura

Algumas medidas aplicadas no ambiente de produção:

Banco de dados não exposto diretamente à internet
API acessada externamente somente pelo Nginx
Credenciais armazenadas fora do código-fonte
HTTPS habilitado
Arquivos de ambiente com permissões restritas
Serviços configurados para reinicialização automática
Separação entre configurações locais e de produção

A autenticação de usuários e o controle de acesso aos endpoints estão planejados para uma próxima versão.

Estrutura do backend
src/main/java/br/com/leofe/runninginsightsapi
├── controller
├── dto
├── entity
├── exception
├── repository
├── service
└── RunningInsightsApiApplication.java
src/main/resources
├── db/migration
└── application.properties
Camadas
controller: recebe e responde às requisições HTTP
dto: representa os dados de entrada e saída
entity: mapeia os dados persistidos
repository: realiza o acesso ao banco
service: concentra as regras da aplicação
exception: centraliza o tratamento de erros
Screenshots
Dashboard

Cadastro de treino

Histórico de treinos

Arquitetura

As imagens serão adicionadas à pasta docs/images.

Roadmap
Versão 1
 CRUD completo de treinos
 Cálculo automático de pace
 Dashboard responsivo
 Integração frontend e backend
 PostgreSQL com Docker
 Migrations com Flyway
 Documentação com Swagger
 Deploy na Oracle Cloud
 Nginx e proxy reverso
 Domínio próprio
 HTTPS
Próximas versões
 Autenticação e login
 Controle de acesso por usuário
 Recuperação de senha
 Filtros por período e tipo de treino
 Gráficos de evolução
Comparação entre treinos
Paginação
Testes unitários e de integração adicionais
 Monitoramento da aplicação
 Rotina automatizada de backup
Integração com plataformas de corrida

## Contratos analíticos do dashboard

Os endpoints analíticos usam a data atual do relógio da aplicação e o fuso
horário configurado na JVM.

- `GET /metrics/progress?period=7|30|90|all`: resumo ponderado do período.
- `GET /metrics/timeline?period=7|30|90|all&groupBy=day|week|month`:
  série temporal com intervalos vazios preenchidos.
- `GET /metrics/records`: maior distância, melhor pace, maior duração, maior
  elevação, maior cadência e maior efeito de treino.

Para `period=all`, o início é a data do treino mais antigo até a data atual.
Quando não há treinos, `startDate` é `null` e a timeline retorna `points: []`.
Treinos com data futura não fazem parte dos contratos analíticos.

Semanas começam na segunda-feira. O primeiro e o último intervalo são
limitados pelas datas do período. Pontos sem treino retornam totais zerados e
médias `null`.

O pace agregado é sempre ponderado (`duração total / distância total`). Em
empates de recordes, vence o treino mais recente; se as datas forem iguais,
vence o maior identificador.
Aprendizados

O desenvolvimento do Running Insights permitiu aplicar conhecimentos de:

arquitetura em camadas
desenvolvimento de APIs REST
modelagem e persistência de dados
integração entre frontend e backend
migrations de banco de dados
containerização
configuração de ambiente Linux
deploy em cloud
DNS e domínio
proxy reverso
certificados HTTPS
gerenciamento de serviços
versionamento com Git e GitHub

Mais do que implementar um CRUD, o projeto possibilitou compreender o caminho completo de uma aplicação, desde o código até sua execução em um ambiente público de produção.

Autor

Leonardo Ferreira

Desenvolvedor em formação com foco em Java, Spring Boot e desenvolvimento backend.

LinkedIn
GitHub
Portfólio
Running Insights
Licença

Este projeto foi desenvolvido para fins de estudo, portfólio e evolução profissional.


## Agora crie a estrutura das imagens

Na raiz do backend:

```bash
mkdir -p docs/images

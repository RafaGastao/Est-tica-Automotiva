# AutoEstética
Aplicação Java Web para cadastro de clientes e agendamento de serviços em uma estética automotiva. O sistema utiliza Maven, Spring Boot, Thymeleaf e MongoDB Atlas.
## Funcionalidades
### Cliente
- Cadastro autônomo com aceite dos termos de privacidade e da LGPD;
- Login;
- Consulta de serviços com nome, descrição detalhada e preço vigente;
- Agendamento de serviços;
- Edição e cancelamento de agendamentos.
### Gestor
- Login administrativo;
- Cadastro e listagem de tipos de serviço;
- Listagem, edição e exclusão definitiva de clientes;
- Exibição mascarada de CPF, telefone e e-mail na listagem;
- Visualização da agenda diária e semanal;
- Edição e cancelamento de agendamentos.
## Regras de Agendamento
- Não é permitido cadastrar agendamentos em datas passadas;
- Os horários devem seguir uma grade de dez em dez minutos;
- Deve existir uma diferença mínima de vinte minutos entre dois agendamentos ativos;
- Exemplo: um agendamento às `17:30` impede reservas às `17:40`, mas permite uma nova reserva às `17:50`;
- Um agendamento cancelado deixa de bloquear o respectivo horário.
## Tecnologias Utilizadas
- Java JDK 17 ou superior;
- Apache Maven;
- Spring Boot 3.3.5;
- Spring Data MongoDB;
- Thymeleaf;
- MongoDB Atlas;
- BCrypt para proteção das senhas.
## Pré-requisitos
Antes de executar o projeto, instale:
- Java JDK 17 ou superior;
- Apache Maven;
- NetBeans;
- Acesso à internet;
- Uma conta e um cluster configurado no MongoDB Atlas.
## Configuração do MongoDB Atlas
Por segurança, a URI real do banco de dados não é enviada ao GitHub.
1. Na pasta abaixo, localize o arquivo de exemplo:
```text
src/main/resources/application-local.properties.example
Crie uma cópia com o nome:
Adicionar ao chat
application-local.properties
Dentro do novo arquivo, informe sua URI real:
properties
spring.data.mongodb.uri=mongodb+srv://USUARIO:SENHA@SEU_CLUSTER.mongodb.net/AutoEstetica?retryWrites=true&w=majority
Substitua USUARIO, SENHA e SEU_CLUSTER pelos dados cadastrados no MongoDB Atlas.
O arquivo application-local.properties está incluído no .gitignore e não deve ser enviado ao GitHub.
No painel do Atlas, verifique também se o endereço IP do computador está autorizado em Network Access e se o usuário possui permissão de leitura e escrita em Database Access.
Executar pelo NetBeansAbra o NetBeans.
Acesse File > Open Project.
Selecione a pasta AutoEstetica.
Aguarde o Maven baixar as dependências.
Clique com o botão direito sobre o projeto.
Selecione Run.
Acesse no navegador:
Adicionar ao chat
http://localhost:8080

Compilar pelo TerminalAbra o terminal na pasta raiz do projeto e execute:
bash
mvn clean package
O arquivo executável será criado dentro da pasta target.
Executar pelo TerminalExecute diretamente com o Maven:
bash
mvn spring-boot:run
Também é possível executar o arquivo .jar gerado após a compilação:
bash
java -jar target/autoestetica-1.0-SNAPSHOT.jar
Depois, acesse:
Adicionar ao chat
http://localhost:8080
Acesso Inicial do GestorAo executar o sistema pela primeira vez, utilize:
Adicionar ao chat
Login: admin
Senha: 123
Altere essa senha antes de utilizar a aplicação em um ambiente real.
Cadastro do ClienteNa tela inicial, o próprio cliente pode criar uma conta. O formulário solicita:
Nome;
CPF com exatamente 11 números, sem pontos ou traços;
Telefone;
E-mail;
Placas dos veículos;
Senha;
Aceite dos termos de privacidade e da LGPD.
Privacidade e LGPDO sistema registra o aceite dos termos de privacidade e a data do consentimento. CPF, telefone e e-mail aparecem parcialmente mascarados na listagem administrativa para reduzir a exposição de dados pessoais.
A exclusão definitiva de um cliente remove também sua conta de acesso e seus respectivos agendamentos.
Estrutura Principal do ProjetoAdicionar ao chat
src/main/java/com/mycompany/autoestetica
├── controller
├── model
├── repository
└── service
src/main/resources
├── templates
├── application.properties
└── application-local.properties.example

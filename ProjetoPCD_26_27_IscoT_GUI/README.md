# IscoT

Projeto de Programação Concorrente e Distribuída, ISCTE, 2026/27.

Leonor Coelho 	- 129641
Tomás Varela 	- 129375

O IscoT simula a iluminação, a ventilação, a climatização e a rega de uma casa. O utilizador altera as leituras dos sensores e observa nas janelas dos atuadores como a casa reage. Os decisores aplicam as regras de cada divisão e o servidor encaminha as leituras e as ordens.

## Executar o projeto no Eclipse

Para testar o projeto, recomendamos usar os dois dashboards. Criámos o painel do servidor para o iniciar e desligar. O painel dos clientes permite lançar uma configuração completa, ver os processos em execução e alterar os dispositivos durante os testes. As leituras e as mudanças de estado aparecem nas janelas de cada equipamento.

O projeto usa Java e Swing, sem bibliotecas externas. Usámos o JDK 21 para compilar o código. As janelas requerem um ambiente gráfico. Quem já tiver o repositório no computador pode passar diretamente à importação no Eclipse.

```sh
git clone https://github.com/tmcva/IscoT-PCD-2026-27.git
```

1. No Eclipse, escolher `File > Import > General > Existing Projects into Workspace` e selecionar a pasta `ProjetoPCD_26_27_IscoT_GUI` do repositório.
2. Executar [ServerDashboard](src/iscot/server/ServerDashboard.java) com `Run As > Java Application`. O painel inicia o servidor. Aguardar pela mensagem `Servidor iniciado no porto 8080` na consola antes de lançar os clientes.
3. Executar [IscoTDashboard](src/iscot/dashboard/IscoTDashboard.java) da mesma forma. Para correr tudo no mesmo computador, manter `localhost` e o porto `8080`. Se o servidor estiver noutro computador, indicar o endereço desse computador.
4. Clicar em **Carregar configuração inicial**. Numa sessão vazia, abrem-se 16 processos de cliente. Os seis sensores e os seis atuadores têm janelas próprias. Os quatro decisores aparecem na lista do painel e correm sem janela.

Para testar a iluminação, colocar a janela do sensor de luminosidade da sala ao lado da janela da lâmpada. Arrastar o cursor dos 500 lux iniciais até aos 200 lux e soltá-lo. A lâmpada acende e o histórico regista `Lâmpada ligada` com a hora da ação. Subir a leitura para 300 lux e voltar a soltar o cursor. A lâmpada apaga-se. O sensor só publica a leitura no fim de cada arrasto.

Os botões `+ Adicionar dispositivo` e `Remover selecionado` permitem alterar a configuração durante o teste. Para terminar a sessão, usar **Terminar todos** ou fechar o painel. Ambas as opções terminam os clientes lançados por esse painel, incluindo os decisores. Por fim, clicar em **Desligar servidor** no painel do servidor.

## Configuração inicial

A [configuração inicial](src/iscot/dashboard/DeviceConfig.java) passa os limites aos decisores como argumentos de execução. Para experimentar outro valor na mesma divisão, basta remover o decisor no painel e voltar a adicioná-lo com o novo limite.

Sala
- As lâmpadas acendem quando a luminosidade fica abaixo de 300 lux e apagam-se a partir dos 300 lux.
- O decisor pede ventilação quando a humidade do ar ultrapassa os 65 %. Se a leitura descer para 65 % ou menos, cancela o pedido.
- O ar condicionado aquece abaixo dos 22 °C e arrefece acima dos 22 °C. Ao atingir essa temperatura, deixa de aquecer ou arrefecer.

O aquecimento e o arrefecimento têm prioridade sobre a ventilação. Por exemplo, com 18 °C e 90 % de humidade, o ventilador liga e o ar condicionado continua a aquecer. Se a humidade se mantiver acima dos 65 %, o ar condicionado passa a ventilar quando o sensor indicar 22 °C.
Jardim
Um único decisor controla a rega das três zonas do jardim. Cada zona tem o seu próprio sensor de humidade do solo e um atuador de rega.

Quando a humidade do solo fica abaixo de 40 %, a rega dessa zona começa e dura até 10 segundos. Se o sensor indicar 40 % ou mais antes de terminar esse período, a rega para de imediato. Uma nova ordem para ligar a rega durante esse intervalo não reinicia o temporizador.
## Arquitetura

O servidor funciona como intermediário (*message broker*) num modelo de publicação e subscrição. Um sensor publica uma leitura sem precisar de conhecer os decisores que a vão receber. Mantivemos as regras de cada automatismo nos decisores. Assim, podemos usar a mesma classe `TemperatureDecider` na sala e no quarto, com valores de referência diferentes. Cada instância recebe apenas as leituras da sua divisão.

Cada cliente tem um `main` e corre num processo Java próprio. O painel dos clientes usa [ProcessManager](src/iscot/dashboard/ProcessManager.java) para criar esses processos com `ProcessBuilder`. Os clientes comunicam diretamente com o servidor por TCP, mesmo quando são lançados pelo painel.

Ao aceitar uma ligação, o [Server](src/iscot/server/Server.java) cria uma thread [ClientHandler](src/iscot/server/clientHandlers/ClientHandler.java) para esse cliente. O cliente envia um `RegistrationEvent` com a área e o tipo. O servidor atribui um identificador único através de `ClientRegistry` e devolve-o num `RegistrationResponseEvent`. Os decisores e os atuadores enviam depois um `SubscriptionEvent` por cada tópico que pretendem subscrever.

A chave de cada tópico, [TopicKey](src/iscot/server/topics/TopicKey.java), combina a classe do evento com a área. Por exemplo, `LightSensorEvent` em `LivingRoom` e `LightSensorEvent` em `Kitchen` têm filas distintas. A ordem que controla a lâmpada da sala pertence a um terceiro tópico, `AreaLightingOrderEvent` em `LivingRoom`.

O [TopicManager](src/iscot/server/topics/TopicManager.java) cria cada tópico quando recebe a primeira publicação ou subscrição. Cada [Topic](src/iscot/server/topics/Topic.java) guarda os subscritores e mantém os eventos numa fila por ordem de chegada (FIFO). Cada tópico tem uma thread [TopicDispatcher](src/iscot/server/topics/TopicDispatcher.java) que espera até haver um evento e pelo menos um subscritor. Enquanto aguarda as confirmações de uma entrega, os outros tópicos podem continuar a enviar eventos.

## Da leitura à execução de uma ordem

No exemplo da iluminação, a leitura de 200 lux e a ordem para acender a lâmpada são dois eventos distintos. Cada um tem a sua própria entrega.

```mermaid
sequenceDiagram
    participant S as LightSensor
    participant B as Servidor
    participant D as LightingDecider
    participant L as Light
    S->>B: LightSensorEvent (200 lux)
    B->>D: DeliveryEvent com a leitura
    D->>D: Comparar 200 com o limite de 300 lux
    D->>B: ConsumptionConfirmationEvent
    D->>B: AreaLightingOrderEvent (ligar)
    B->>L: DeliveryEvent com a ordem
    L->>B: ConsumptionConfirmationEvent
    L->>L: Acender e verificar o estado
    L->>B: ReceptionConfirmationMessage (OK)
```

Quando se solta o cursor, o componente `SensorControl` chama a função definida em [LightSensor](src/iscot/client/sensors/LightSensor.java). Essa função cria um `LightSensorEvent` e chama `publishEvent()` para enviar a leitura ao servidor. O servidor verifica se o cliente pode publicar aquele tipo de evento na área indicada e coloca-o na respetiva fila.

Ao iniciar a entrega, o servidor guarda os identificadores dos subscritores e envia-lhes um `DeliveryEvent` com a leitura e o número da entrega. O [LightingDecider](src/iscot/client/deciders/LightingDecider.java) determina a ordem, confirma o consumo da leitura e publica a ordem. Se houver duas lâmpadas subscritas na sala, ambas recebem a ordem e cada uma responde ao servidor.

O método `processEvents()` de [Actuator](src/iscot/client/Actuator.java) confirma primeiro o consumo da ordem. Em seguida, [Light](src/iscot/client/actuator/Light.java) atualiza o estado da lâmpada e compara-o com o estado pedido. O resultado segue na segunda confirmação. Uma lâmpada já acesa responde `OK` a uma nova ordem para ligar, sem repetir a entrada no histórico. O ar condicionado responde `NOK` se receber uma ordem para ventilar enquanto está a aquecer ou a arrefecer.

Depois de enviar o evento aos subscritores, o servidor aguarda até cinco segundos pelas confirmações. Nas ordens, as confirmações de consumo e de execução partilham esse prazo. A consola indica se a execução terminou com sucesso, se houve alguma falha ou se faltaram respostas. A fila avança assim que chegam todas as confirmações ou quando o prazo termina. O servidor não retransmite a ordem.

## Fases de desenvolvimento

Seguimos a numeração da versão 4 do enunciado.

1. **Componentes gráficos.** Partimos dos componentes Swing fornecidos. Usámos `SensorControl` para simular as leituras e os ícones de cada equipamento para representar o estado dos atuadores.
2. **Hierarquia de eventos.** Criámos a classe abstrata [Event](src/iscot/events/Event.java), que guarda a área e o instante de criação. As leituras derivam de `SensorEvent` e as ordens de `HighLevelOrderEvent`. O registo, as subscrições e as confirmações têm classes próprias.
3. **Simulação local.** Antes de ligar os clientes ao servidor, imprimimos as leituras na consola e testámos os atuadores com ordens de exemplo. Na versão final, cada atuador apresenta as mudanças de estado e a hora a que ocorreram desde o arranque.
4. **Servidor e ligação inicial.** Implementámos a aceitação de ligações com `ServerSocket`, o registo de cada cliente e a atribuição de identificadores. Ao detetar uma desconexão, o servidor remove o cliente do registo e das subscrições.
5. **Troca de eventos.** Os eventos implementam `Serializable` através de `Event`. Cada ligação usa um `ObjectInputStream` e um `ObjectOutputStream`. Concentrámos o envio e a leitura de objetos em [Client](src/iscot/client/Client.java) e em `ClientHandler`.
6. **Primeiro automatismo.** Ligámos o sensor de humidade do ar, o decisor de ventilação e o ventilador através do servidor. Reutilizámos o mesmo mecanismo de publicação e subscrição na iluminação, na rega e na climatização.
7. **Controlo do consumo.** Implementámos o [ModifiedCountdownLatch](src/iscot/coordination/ModifiedCountdownLatch.java) com `synchronized`, `wait` e `notifyAll`. Cada [TopicDelivery](src/iscot/server/topics/TopicDelivery.java) guarda os clientes que ainda têm de responder. O contador diminui apenas na primeira resposta de cada cliente. O identificador da entrega impede que uma resposta atrasada conte para a entrega seguinte.
8. **Confirmação da execução (extra).** Acrescentámos um segundo contador às entregas de ordens. Cada atuador implementa `executeOrder()` e `isOrderFulfilled()`. O servidor reúne as respostas `OK` e `NOK` enviadas através de [ReceptionConfirmationMessage](src/iscot/events/delivery/ReceptionConfirmationMessage.java) e regista o resultado da entrega.

## Execução pelo terminal

Na pasta `ProjetoPCD_26_27_IscoT_GUI`, compilar os dois painéis e as classes de que dependem.

```sh
javac -encoding UTF-8 -sourcepath src -d bin src/iscot/server/ServerDashboard.java src/iscot/dashboard/IscoTDashboard.java
```

Executar cada linha num terminal separado, pela ordem indicada.

```sh
java -cp bin iscot.server.ServerDashboard
java -cp bin iscot.dashboard.IscoTDashboard
```

Também é possível testar apenas a iluminação sem abrir os painéis. Com o porto 8080 livre, executar cada linha num terminal separado.

```sh
java -cp bin iscot.server.Server
java -cp bin iscot.client.actuator.Light localhost 8080 LivingRoom
java -cp bin iscot.client.deciders.LightingDecider localhost 8080 LivingRoom 300
java -cp bin iscot.client.sensors.LightSensor localhost 8080 LivingRoom
```

Os primeiros argumentos de cada cliente são o endereço, o porto e a área. As áreas aceites são `LivingRoom`, `BedRoom`, `Kitchen`, `WC` e `Garden`. A classe executada determina o tipo enviado no registo. No exemplo, o último argumento de `LightingDecider` é o limite de luminosidade em lux.

## Limitação da confirmação de rega

Os três atuadores do jardim partilham o mesmo tópico. A zona vem indicada na ordem. Cada instância de [Irrigation](src/iscot/client/actuator/Irrigation.java) verifica se a ordem lhe diz respeito. O atuador da zona indicada confirma o início da rega quando arranca o temporizador. Os restantes ignoram a ordem e respondem `OK`.

Se só estiverem ligados os atuadores das zonas 1 e 2, o servidor pode anunciar sucesso para uma ordem da zona 3 sem que a rega se inicie. Para verificar a execução, é preciso consultar o histórico do atuador da zona indicada, onde ficam registadas as horas de início e de fim.

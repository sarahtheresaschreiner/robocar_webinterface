#include <WiFi.h>
#include <WebSocketsClient.h>
#include <Arduino.h>

// Steuerung
bool fahrenGestattet = false;
bool hasTurnedPrv = false;
int lichtCounter = 20;

// Motoren
int IN1_Motor = 18;
int IN2_Motor = 19;
int IN3_Motor = 21;
int IN4_Motor = 22;
int ENB_Motor = 25;
int ENA_Motor = 26;

// Ultraschallsensor (Entfernung/Hindernis-Erkennung)
int trig = 13;
int echo = 14;
float duration, distance;

// Lichterkennung
int lichtSensorL = 32;
int lichtSensorR = 33;
int licht3v = 23;
bool rLichtErkannt;
bool lLichtErkannt;

// WLAN-Spezifikationen
const char* ssid = "AutoWLAN";
const char* password = "abcd";

// Spezifikationen und Variablen des Javalin-Servers für die WebSocket-Verbindung
const char* serverIP = "192.168.4.2";
const int serverPort = 7070;
WebSocketsClient webSocket;
TaskHandle_t websocketTaskHandle;

// webSocketEvent: Diese Methode behandelt Ereignisse, die bei der WebSocket-Verbindung auftreten können. 
// Sie behandelt, wenn ein Server eine Verbindung mit dem ESP herstellt oder die Verbindung getrennt wird.
// Die detaillierte Verarbeitung übernimmt die Library selbst. Hier geht es nur um die Auswirkungen 
// auf den Programmablauf bzw. den Loop. 
// Außerdem verarbeitet diese Methode eingehende Nachrichten der WebSocket-Verbindung. 
void webSocketEvent(WStype_t type, uint8_t* payload, size_t length) {
  switch (type) {
    case WStype_CONNECTED:                                  // Verbunden
      Serial.println("Javalin verbunden!");
      break;
    case WStype_DISCONNECTED:
      Serial.println("Verbindung getrennt!");
      break;
    case WStype_TEXT:
      if (strcmp((char*)payload, "Bye.") == 0) {
        webSocket.disconnect();
      }else if (strcmp((char*)payload, "START") == 0){
        fahrenGestattet = true;
        webSocket.sendTXT("0005");                           // Start-Kommando empfangen
      }else if (strcmp((char*)payload, "STOPP") == 0){
        fahrenGestattet = false;
      }

      Serial.printf("Empfangen: %s\n", payload);
      break;
  }
}
 
// Die Methode websocketTask startet eine separate Schleife, die webSocket.loop() aufruft.
// Sie funktioniert ähnlich wie ein Thread. webSocket.loop() ist notwendig, um die WebSocket-Verbindung aufrechtzuerhalten.
void websocketTask(void* parameter) {
  for (;;) {
    webSocket.loop();

    // Kurze Pause, damit andere Tasks laufen können
    vTaskDelay(pdMS_TO_TICKS(1));
  }
}

// Diese Methode startet das WLAN, erstellt eine WebSocket-Verbindung und startet diese.
// Außerdem startet sie websocketTask().
void setupWiFiUndSocket() {
  WiFi.mode(WIFI_AP);
  WiFi.softAP(ssid, password);

  webSocket.begin(serverIP, serverPort, "/car");
  webSocket.onEvent(webSocketEvent);

  // Eigenen Task starten
  xTaskCreatePinnedToCore(
    websocketTask,         // Funktion
    "WebSocket Task",      // Name
    10000,                 // Stack-Größe
    NULL,                  // Parameter
    1,                     // Priorität
    &websocketTaskHandle,  // Task Handle
    0                      // CPU Core (0 oder 1)
  );
}

void setup() {
  Serial.begin(600);
  setupWiFiUndSocket();
  // pinMode(LED_BUILTIN, OUTPUT);
  pinMode(IN1_Motor, OUTPUT);
  pinMode(IN2_Motor, OUTPUT);
  pinMode(IN3_Motor, OUTPUT);
  pinMode(IN4_Motor, OUTPUT);
  pinMode(ENA_Motor, OUTPUT);
  pinMode(ENB_Motor, OUTPUT);
  pinMode(trig, OUTPUT);
  pinMode(echo, INPUT);
  pinMode(lichtSensorL, INPUT);
  pinMode(lichtSensorR, INPUT);
  pinMode(licht3v, OUTPUT);
  digitalWrite(licht3v, HIGH);
}



void loop() {
  // if(!fahrenGestattet){
  //   return;
  // }

  hindernisAusweichenLoopPart();
  if(hasTurnedPrv){
    return;
  }
  // lichtAusrichtenLoopPart();

  // lichtCounter++;
  
  vorwaerts(50);

  // Serial.println(analogRead(lichtSensorR));
  // delay(100);
}

// Diese Methode kontrolliert den Abstand zu möglichen Hindernissen.
// Sie dreht das Fahrzeug, falls es ein Hindernis in weniger als 30cm Entfernung erkennt.
void hindernisAusweichenLoopPart(){
  measureDistance();

  if(distance <= 30 && distance != -1){
    Serial.println(distance);
    webSocket.sendTXT("1003");
    links(500);
    hasTurnedPrv = true;
  }else{
    if(hasTurnedPrv){
      lichtCounter = 20;
    }
    hasTurnedPrv = false;
  }
}

// Diese Methode richtet das Fahrzeug bei jedem 20. Schleifendurchlauf am Licht aus.
void lichtAusrichtenLoopPart(){
  if(lichtCounter >= 10){
    verarbeiteLicht();
    lichtCounter = 0;
  }
}

// Diese Methode prüft, aus welcher Richtung das Licht kommt, und dreht das Fahrzeug entsprechend.
// Wenn das Licht nicht vor dem Fahrzeug ist, sendet die Methode eine entsprechende Nachricht an den Javalin-Server.
void verarbeiteLicht() {
  bool geradeausLicht = false;
  int i = 0;
  while(!geradeausLicht && i<5){  
    erkenneLicht();
    if (lichtGeradeaus()) {             
      geradeausLicht = true;
    } else if (lichtRechts()) {
      webSocket.sendTXT("0002");
      rechts(250);
    } else if (lichtLinks()) {
      webSocket.sendTXT("0001");
      links(250);
    } else if (keinLicht()) {
      webSocket.sendTXT("1002");
      rechts(500);
    }
    i++;
  }
  if(!geradeausLicht){
    webSocket.sendTXT("1004");            // Kein Licht gefunden. Fahrt in aktuelle Richtung!
  }
}

// Diese Methode gibt true zurück, wenn sich das Licht direkt vor dem Fahrzeug befindet.
bool lichtGeradeaus(){
  return lLichtErkannt && rLichtErkannt;
}

// Diese Methode gibt true zurück, wenn sich das Licht rechts vom Fahrzeug befindet.
bool lichtRechts(){
  return rLichtErkannt && !lLichtErkannt;
}

// Diese Methode gibt true zurück, wenn sich das Licht links vom Fahrzeug befindet.
bool lichtLinks(){
  return lLichtErkannt && !rLichtErkannt;
}

// Diese Methode gibt true zurück, wenn kein Licht erkannt wird.
bool keinLicht(){
  return !rLichtErkannt && !lLichtErkannt;
}

// Diese Methode prüft, ob Licht auf die Fotowiderstände fällt, und setzt die Variablen 
// lLichtErkannt und rLichtErkannt entsprechend auf true oder false.
void erkenneLicht() {
  lLichtErkannt = true;
  for (int i = 0; i < 10; i++) {
    int licht = analogRead(lichtSensorL);
    Serial.println(licht);
    if (licht > 500) {
      lLichtErkannt = false;
      break;
    }
    delay(5);
  }

  rLichtErkannt = true;
  for (int i = 0; i < 10; i++) {
    int licht = analogRead(lichtSensorR);
    Serial.println(licht);
    if (licht > 500) {
      rLichtErkannt = false;
      break;
    }
    delay(5);
  }
}

// Diese Methode lässt das Fahrzeug für die angegebene Dauer (in Millisekunden) vorwärtsfahren.
void rueckwaerts(int duration) {
  digitalWrite(IN1_Motor, LOW);
  digitalWrite(IN2_Motor, HIGH);
  analogWrite(ENA_Motor, 150);

  digitalWrite(IN3_Motor, HIGH);
  digitalWrite(IN4_Motor, LOW);
  analogWrite(ENB_Motor, 150);

  delay(duration);

  alleMotorenAusschalten();
}

// Diese Methode lässt das Fahrzeug für die angegebene Dauer (in Millisekunden) rückfärtsfahren.
void vorwaerts(int duration) {
  digitalWrite(IN1_Motor, HIGH);
  digitalWrite(IN2_Motor, LOW);
  analogWrite(ENA_Motor, 150);

  digitalWrite(IN3_Motor, LOW);
  digitalWrite(IN4_Motor, HIGH);
  analogWrite(ENB_Motor, 150);

  delay(duration);

  alleMotorenAusschalten();
}

// Diese Methode lässt das Fahrzeug für die angegebene Dauer (in Millisekunden) nach rechts drehen.
void rechts(int duration) {
  digitalWrite(IN1_Motor, HIGH);
  digitalWrite(IN2_Motor, LOW);
  analogWrite(ENA_Motor, 200);

  digitalWrite(IN3_Motor, HIGH);
  digitalWrite(IN4_Motor, LOW);
  analogWrite(ENB_Motor, 200);

  delay(duration);

  alleMotorenAusschalten();
}

// Diese Methode lässt das Fahrzeug für die angegebene Dauer (in Millisekunden) nach links drehen.
void links(int duration) {
  digitalWrite(IN1_Motor, LOW);
  digitalWrite(IN2_Motor, HIGH);
  analogWrite(ENA_Motor, 200);

  digitalWrite(IN3_Motor, LOW);
  digitalWrite(IN4_Motor, HIGH);
  analogWrite(ENB_Motor, 200);

  delay(duration);

  alleMotorenAusschalten();
}

// Diese Methode schaltet alle vier Motoren aus.
void alleMotorenAusschalten(){
  digitalWrite(IN1_Motor, LOW);
  digitalWrite(IN2_Motor, LOW);
  digitalWrite(IN3_Motor, LOW);
  digitalWrite(IN4_Motor, LOW);
}

// Diese Methode misst die Entfernung zu Hindernissen und speichert sie in distance (in Zentimetern).
void measureDistance(){  // verwendet echo, trig, -> vcc liegt auf 3V



    
  digitalWrite(trig, LOW);
  delayMicroseconds(2);
  digitalWrite(trig, HIGH);
  delayMicroseconds(10);
  digitalWrite(trig, LOW);

  duration = pulseIn(echo, HIGH, 30000);

  if(duration == 0){
    distance = -1;
    return;
  }

  distance = (duration * .0343) / 2;
}
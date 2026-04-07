# VPN Client - Java Application

Et professionelt VPN-klient-program bygget med Java 17, JavaFX og OpenVPN integration.

## Om Projektet

VPN Client er en moderne, brugervenllig applikation til administration og forbindelse til VirtuaL Private Networks (VPN). Appen giver brugerne mulighed for at forbinde til VPN-servere, administrere forbindelses-profiler, og se real-time forbindelses-logs og -historik.

### Hvad Appen Gør

- 🔒 **VPN-forbindelser**: Forbind til VPN-servere via OpenVPN
- 📊 **Server-management**: Vælg blandt flere forudkonfigurerede VPN-servere
- 📁 **Profil-import**: Importér dine egne `.ovpn` profiler fra VPN-providere
- 🌐 **IP-visning**: Se dine publiske IPv4 og IPv6 adresser når forbundet
- 📈 **Forbindelses-historik**: Spor alle dine forbindelser med tidsangivelser
- 📋 **Real-time logs**: Vej forbindelses-logs og fejlmeldinger i realtid
- ⏱️ **Ping-tjek**: Test forbindelseskvalitet til servere

## Teknologier

### Backend

- **Java 17** - Moderne Java runtime med LTS support
- **Maven** - Projekt- og byggestyring
- **OpenVPN** - Rigtig VPN-forbindelsesteknologi
- **SLF4J 2.0.9** - Logging framework
- **Logback 1.4.11** - SLF4J implementering
- **Gson 2.10.1** - JSON parsing og serialisering
- **JUnit 4.13.2** - Unit testing
- **Mockito 4.11.0** - Mocking for tests

### Frontend

- **JavaFX 21.0.2** - Moderne GUI framework
- **BorderPane Layout** - Struktureret UI layout
- **TabPane** - Tabbed interface for logs og historik
- **ComboBox** - Server-dropdown liste
- **ListView** - Forbindelses-historik visning
- **TextArea** - Real-time log-visning

### Arkitektur

Projektet bruger **MVC (Model-View-Controller)** pattern:

#### Model Layer (`com.vpn.model`)

- `VPNServer.java` - VPN-server entitet
- `ConnectionState.java` - Forbindelses-tilstand enum
- `ConnectionLog.java` - Forbindelses-log indgang
- `ConnectionProfile.java` - VPN-profil repræsentation

#### Service Layer (`com.vpn.service`)

- `VpnService.java` - Core VPN-orchestration og tilstandsstyring
- `OpenVpnWrapper.java` - OpenVPN process-wrapper
- `NetworkService.java` - Netværks-utilities (ping, IP-lookup)

#### UI Layer (`com.vpn.ui`)

- `MainWindow.java` - Hoved-applikationsvindue med alle UI-komponenter

#### Utilities (`com.vpn.util`)

- `ConfigParser.java` - Parser for `.ovpn` profiler
- `AppConstants.java` - Applikations-konstanter og paths

## Projekt-Struktur

```
vpn-java/
├── src/
│   ├── main/
│   │   ├── java/com/vpn/
│   │   │   ├── model/           # Data models
│   │   │   ├── service/         # Business logic
│   │   │   ├── ui/              # JavaFX UI
│   │   │   └── util/            # Utilities
│   │   └── resources/
│   │       └── logback.xml      # Logging configuration
│   └── test/
│       └── java/com/vpn/        # Unit tests
├── profiles/                     # VPN profiler
├── pom.xml                       # Maven configuration
└── README.md                     # Documentation
```

## Installation & Setup

### Krav

- **Java 17+** (Eclipse Adoptium JDK 17.0.4+)
- **Maven 3.6+** (eller mvnd daemon)
- **OpenVPN 2.6+** (installeret på Windows)

### Build

```bash
# Clean build
mvn clean compile

# Build med JavaFX
mvn clean compile javafx:run

# Med mvnd (hurtigere)
mvnd clean compile javafx:run
```

### Køring

```bash
# Start applikationen
mvn javafx:run

# Eller med mvnd
mvnd javafx:run
```

## Brug af Applikationen

### 1. Forbindelse til VPN-Server

1. Vælg en server fra dropdown-listen
2. Klik "**Connect**" knap
3. Applikationen viser forbindelses-status
4. Se IPv4/IPv6 adresse når forbundet

### 2. Import af Profil

1. Klik "**Import Profile**" knap
2. Vælg en `.ovpn` fil fra din computer
3. Profilen gemmes i: `C:\Users\[YourUser]\.vpn-client\profiles\`
4. Du kan nu forbinde med importeret profil

### 3. Tjek Server-Latency

1. Vælg en server
2. Klik "**Check Ping**" knap
3. Se ping-tid i millisekunder

### 4. Vis Forbindelses-Historik

1. Klik på "**Connection History**" tab
2. Se all forbindelser med start/slut-tid
3. Se varighed og status for hver forbindelse

### 5. Se Real-time Logs

1. Klik på "**Logs**" tab
2. Se alle application- og OpenVPN-logs
3. Fejlmeddelelser vises som rød tekst

## Forudkonfigurerede Servere

Applikationen kommer med 7 forudkonfigurerede VPN-servere:

- 🇩🇰 DK - Copenhagen (Denmark)
- 🇸🇪 SE - Stockholm (Sweden)
- 🇳🇴 NO - Oslo (Norway)
- 🇺🇸 US - New York (USA)
- 🇬🇧 GB - London (UK)
- 🇳🇱 NL - Amsterdam (Netherlands)
- 🇫🇷 FR - Paris (France)

## Konfiguration

### OpenVPN Path

Windows: `C:\Program Files\OpenVPN\bin\openvpn.exe`

Kan ændres i `src/main/java/com/vpn/util/AppConstants.java`

### Logging

Logs gemmes i: `logs/vpn-client.log`

Log-konfiguration: `src/main/resources/logback.xml`

## Development

### Køre Tests

```bash
mvn test
```

### Maven Dependencies

Se `pom.xml` for komplet liste over dependencies.

Vigtige versioner:

- JavaFX: 21.0.2
- SLF4J: 2.0.9
- Gson: 2.10.1

## Fejlfinding

### "OpenVPN process exited with code 1"

- Check at OpenVPN er installeret på `C:\Program Files\OpenVPN\`
- Verificer `.ovpn` profil format
- Se logs for detaljer: `Logs` tab

### "Connection timeout"

- Serveren svarede ikke inden timeout (10 sekunder)
- Check internetforbindelse
- Prøv anden server
- Verificer `.ovpn` profil credentials

### "Failed to import profile"

- Check at fil er `.ovpn` format
- Verificer fil-permissions
- Prøv gem profil manuelt i `C:\Users\[YourUser]\.vpn-client\profiles\`

## Performance

- **UI Response Time**: < 100ms
- **Connection Attempt**: 10 sekunder timeout
- **Logging**: Threadsafe med concurrent collections
- **Memory**: ~200MB (JavaFX + OpenVPN)

## Security

- Alle forbindelses-data behandles lokalt
- Logs lagres i plain-text (ingen kryptering på lager)
- Certificater/keys skal behandles sikkert når importeres
- Ingen data sendes til eksterne servere

## Licensering

License: MIT (eksempel - sæt din egen)

## Kontakt & Support

For spørgsmål eller bug-reports, kontakt udvikler.

---

**Udviklet med**: Java 17 | JavaFX | OpenVPN | Maven

**Seneste Update**: April 2026

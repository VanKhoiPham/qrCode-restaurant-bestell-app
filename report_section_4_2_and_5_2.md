# 4. Vergleichen in bestimmte Phase

## 4.2 Implementierung

Dieser Abschnitt dokumentiert die technische Umsetzung und die strukturellen Unterschiede zwischen der ursprünglichen Version (Version 1) und der KI Version (Version 2) des Backend-Systems. Die Änderungen betreffen die Paketstruktur, das Datenzugriffsmuster, das Abhängigkeitsmanagement sowie die Organisation gemeinsamer Domänenobjekte.

### 4.2.1 Projektstruktur (Project Structure)

**Version 1: Schichtenarchitektur (Layered Architecture)**
In der ersten Iteration wurde der Quellcode horizontal nach technischen Schichten organisiert. Dies führte dazu, dass Klassen, die zu einer fachlichen Funktion gehörten, über verschiedene Pakete verteilt waren.

*Listing 1: Dateistruktur in Version 1*
```text
src/main/java/com/example
├── entity                  // Alle Datenbankmodelle
│   ├── GuestSession.java
│   ├── OrderItem.java
│   └── TableEntity.java
├── service                 // Die gesamte Geschäftslogik
│   ├── GuestSessionService.java
│   ├── OrderService.java
│   └── BillingService.java
└── resource                // Alle REST-Endpunkte
    ├── GuestSessionResource.java
    └── OrderResource.java
```

**Version 2: Komponentenarchitektur (Component-based Architecture)**
In der zweiten Iteration wurde die Struktur vertikal nach fachlichen Domänen (*Features*) reorganisiert. Jedes Paket repräsentiert nun ein eigenständiges Modul, das alle notwendigen Schichten beinhaltet.

*Listing 2: Dateistruktur in Version 2*
```text
src/main/java/com/example
├── guestsession            // Modul für Gästesitzungen
│   ├── model/GuestSession.java
│   ├── repository/GuestSessionRepository.java
│   ├── service/GuestSessionService.java
│   └── rest/GuestSessionResource.java
├── order                   // Modul für Bestellungen
│   ├── model/OrderItem.java
│   ├── repository/OrderItemRepository.java
│   ├── service/OrderService.java
│   └── rest/OrderResource.java
└── common                  // Gemeinsam genutzte Ressourcen
    └── domain (Enums: OrderStatus, PaymentMethod)
```

### 4.2.2 Datenzugriffsmuster (Data Access Pattern)

**Version 1: Active Record Pattern**
Die Entitätsklassen erbten direkt von `PanacheEntity` und waren sowohl für die Datenhaltung als auch für die Datenbankoperationen verantwortlich. Der Zugriff erfolgte über statische Methoden.

*Listing 3: Entität in Version 1*
```java
// com.example.entity.GuestSession.java
@Entity
public class GuestSession extends PanacheEntity {
    public String nickname;
    public boolean active;
    
    // Keine separate Repository-Klasse.
    // Nutzung im Code: GuestSession.findById(id);
}
```

**Version 2: Repository Pattern**
Die Entitäten wurden zu reinen Datenobjekten (*POJOs*) reduziert. Die Datenbanklogik wurde in dedizierte Repository-Klassen ausgelagert, die das Interface `PanacheRepository` implementieren.

*Listing 4: Entität und Repository in Version 2*
```java
// com.example.guestsession.model.GuestSession.java
@Entity
@Table(name = "guest_sessions")
public class GuestSession extends PanacheEntity {
    public String nickname;
    // Enthält keine Logik mehr
}

// com.example.guestsession.repository.GuestSessionRepository.java
@ApplicationScoped
public class GuestSessionRepository implements PanacheRepository<GuestSession> {
    // Kapselt spezifische Datenbankabfragen
    public List<GuestSession> listActiveByTable(Table table) {
        return list("table = ?1 and active = true", table);
    }
}
```

### 4.2.3 Geschäftslogik und Abhängigkeiten (Business Logic & Dependencies)

**Version 1: Implizite Abhängigkeiten**
Die Services griffen direkt auf die statischen Methoden der Entitäten zu (*Hard Dependencies*). Es war nicht ersichtlich, welche externen Ressourcen eine Klasse benötigte.

*Listing 5: Service-Implementierung in Version 1*
```java
// com.example.service.OrderService.java
public class OrderService {
    public void placeOrder(Long sessionId, Long menuId) {
        // Direkter, statischer Zugriff auf die Datenbank
        GuestSession session = GuestSession.findById(sessionId);
        MenuItem item = MenuItem.findById(menuId);
        
        if (session == null) throw new NotFoundException();
        
        OrderItem order = new OrderItem();
        order.session = session;
        order.item = item;
        order.persist(); // Speichern direkt über die Entität
    }
}
```

**Version 2: Dependency Injection (CDI)**
Die Services nutzen nun *Dependency Injection*, um Instanzen der Repositories zu erhalten. Abhängigkeiten werden explizit deklariert, was die Modularität erhöht.

*Listing 6: Service-Implementierung in Version 2*
```java
// com.example.order.service.OrderService.java
@ApplicationScoped
public class OrderService {
    
    // Explizite Deklaration der Abhängigkeiten
    @Inject GuestSessionRepository guestSessionRepository;
    @Inject MenuItemRepository menuItemRepository;
    @Inject OrderItemRepository orderItemRepository;

    public void placeOrder(Long sessionId, Long menuId) {
        // Zugriff über die injizierten Repositories
        GuestSession session = guestSessionRepository.findById(sessionId);
        MenuItem item = menuItemRepository.findById(menuId);
        
        if (session == null) throw new NotFoundException();
        
        OrderItem order = new OrderItem();
        order.guestSession = session;
        order.menuItem = item;
        orderItemRepository.persist(order); // Speichern über das Repository
    }
}
```

### 4.2.4 Gemeinsame Domänenlogik (Shared Domain Logic)

**Version 1: Verteilte Definitionen**
In der ursprünglichen Version waren Aufzählungstypen (*Enums*) oft direkt in den Paketen definiert, in denen sie zuerst verwendet wurden. Dies führte zu problematischen Abhängigkeiten, wenn andere Module diese Typen ebenfalls benötigten.

*Listing 7: Problem der zirkulären Abhängigkeit in Version 1*
```java
// com.example.entity.Order.java
package com.example.entity;
// OrderStatus ist hier definiert, wird aber auch von Payment benötigt
public enum OrderStatus { NEW, PAID, CANCELED }

// com.example.service.BillingService.java
package com.example.service;
import com.example.entity.OrderStatus; // Billing hängt von Order ab
// Wenn Order auch Billing benötigt, entsteht ein Zyklus.
```

**Version 2: Zentralisiertes Common-Modul**
Ein dediziertes `common`-Modul wurde eingeführt (`com.example.common`). Dieses Modul enthält universelle Domänenobjekte, die von mehreren Komponenten (z. B. `order` und `payment`) verwendet werden. Dies verhindert zirkuläre Abhängigkeiten und stellt sicher, dass Basistypen zentral verwaltet werden.

*Listing 8: Zentralisierte Definition in Version 2*
```java
// com.example.common.domain.OrderStatus.java
package com.example.common.domain;

public enum OrderStatus {
    NEW, IN_PROGRESS, DONE, PAID, CANCELED;
    
    // Enthält auch gemeinsame Logik
    public boolean canTransitTo(OrderStatus to) {
        // Zustandsübergangslogik...
    }
}

// Nutzung in verschiedenen Modulen ohne gegenseitige Abhängigkeit:
// com.example.order.model.OrderItem importiert com.example.common.domain.OrderStatus
// com.example.payment.service.BillingService importiert com.example.common.domain.OrderStatus
```

### 4.2.5 Zusammenfassung der Änderungen (Summary)

Die nachfolgende Tabelle fasst die wesentlichen implementatorischen Unterschiede zusammen:

| Merkmal | Version 1 (Ursprünglich) | Version 2 (KI) |
| :--- | :--- | :--- |
| **Architekturstil** | Schichtenarchitektur (Layered) | Komponentenarchitektur (Component-based) |
| **Paketstruktur** | `entity`, `service`, `resource` | `guestsession`, `order`, `payment`, `common` |
| **Datenzugriff** | Active Record Pattern (Statisch) | Repository Pattern (Instanzbasiert) |
| **Abhängigkeiten** | Implizit (Hard-coded) | Explizit (Dependency Injection) |
| **Entitäten** | Logik + Daten (Rich Domain Model) | Reine Datencontainer (Anemic Domain Model) |

# 5. Vergleichende Analyse

## 5.2 Vergleichende Analyse der Codequalität

Um die Qualitätsunterschiede zwischen der ursprünglichen Version (Version 1) und der KI Version (Version 2) objektiv zu bewerten, werden etablierte Metriken des Software-Engineerings herangezogen. Die Analyse konzentriert sich auf fünf Kernkriterien.

### 5.2.1 Kopplung und Kohäsion (Coupling & Cohesion)
Das fundamentale Designprinzip "Low Coupling, High Cohesion" (Lose Kopplung, Hohe Kohäsion) dient als Hauptindikator für die Strukturqualität.

*   **Version 1 (Layer-based): Hohe Kopplung, Niedrige Kohäsion**
    Dateien, die zu einem fachlichen Feature gehören (z. B. *Order*), waren über die Pakete `entity`, `service` und `resource` verstreut. Änderungen an einer Funktion erforderten Eingriffe an mehreren Orten. Zudem fungierte das `service`-Paket als "Sammelbecken" für jegliche Logik (*God Package*), was die Kohäsion massiv verringerte.

*   **Version 2 (Component-based): Lose Kopplung, Hohe Kohäsion**
    Das Paket `com.example.order` kapselt nun alle Aspekte der Bestellverwaltung. Es besitzt eine hohe Kohäsion, da Model, Repository und Service eng zusammenliegen. Die Abhängigkeiten zu anderen Modulen (z. B. `payment`) sind minimiert und klar definiert.

### 5.2.2 Testbarkeit (Testability)
Dieses Kriterium bewertet, wie effizient automatisierte Unit-Tests erstellt werden können.

*   **Version 1 (Active Record): Schwer testbar**
    Die Verwendung statischer Methoden wie `GuestSession.findById()` erzeugt eine harte Abhängigkeit zur Datenbank. Tests erfordern eine laufende Datenbankinstanz, was sie langsam und komplex in der Konfiguration macht (*Integration Tests* statt *Unit Tests*).

    *Listing 9: Problem beim Testen in Version 1*
    ```java
    // Schwer zu mocken, da statisch
    public void placeOrder(Long id) {
        GuestSession s = GuestSession.findById(id); // Ruft echte DB auf
    }
    ```

*   **Version 2 (Repository Pattern): Leicht testbar**
    Durch die Verwendung von Repositories können Abhängigkeiten in Tests trivial durch Attrappen (*Mocks*) ersetzt werden. Tests laufen rein im Arbeitsspeicher (In-Memory) und benötigen Millisekunden.

    *Listing 10: Einfaches Mocking in Version 2*
    ```java
    @Test
    public void testPlaceOrder() {
        // Repository wird gemockt -> Keine echte DB nötig
        Mockito.when(mockRepo.findById(1L)).thenReturn(new GuestSession());
        service.placeOrder(1L);
    }
    ```

### 5.2.3 Wartbarkeit (Maintainability)
Hier wird bewertet, wie verständlich der Code für neue Entwickler ist und wie aufwändig Erweiterungen sind.

*   **Version 1: Implizite Abhängigkeiten**
    Abhängigkeiten waren im Code versteckt. Ein Entwickler musste die Implementierung einer Methode lesen, um zu erkennen, dass sie intern auf `TableEntity` zugreift.

    *Listing 11: Versteckte Abhängigkeit in Version 1*
    ```java
    public class GuestSessionService {
        public void createSession(String code) {
            // Abhängigkeit zu TableEntity ist in der Methode versteckt
            TableEntity t = TableEntity.find("code", code).firstResult();
        }
    }
    ```

*   **Version 2: Explizite Abhängigkeiten**
    Durch *Dependency Injection* (`@Inject`) im Kopf der Klasse ist sofort ersichtlich, welche Ressourcen ein Service benötigt.

    *Listing 12: Klare Abhängigkeit in Version 2*
    ```java
    public class GuestSessionService {
        // Abhängigkeit ist sofort sichtbar
        @Inject TableRepository tableRepository;
        
        public void createSession(String code) {
            Table t = tableRepository.findByCode(code);
        }
    }
    ```

### 5.2.4 Skalierbarkeit (Scalability)
Bewertet die Fähigkeit des Systems, bei wachsenden Anforderungen erweitert oder verteilt zu werden.

*   **Version 1: Monolithisch**
    Aufgrund der starken Verzahnung der Klassen war es kaum möglich, einzelne Komponenten (z. B. das *Payment*-System) zu isolieren, um sie beispielsweise auf einem dedizierten Server zu betreiben.

*   **Version 2: Modular**
    Das Modul `payment` ist nun logisch entkoppelt. Sollte das System wachsen, kann dieser Ordner mit minimalem Aufwand in einen eigenständigen Microservice extrahiert werden, da die Schnittstellen zu anderen Modulen klar definiert sind.

### 5.2.5 Abstraktion (Abstraction)
Bewertet die Unabhängigkeit der Geschäftslogik von der zugrundeliegenden Technologie.

*   **Version 1: Technologie-gebunden**
    Die Geschäftslogik war durch die Vererbung von `PanacheEntity` fest an das Framework Hibernate/JPA gekoppelt.

    *Listing 13: Kopplung an Framework in Version 1*
    ```java
    // "extends PanacheEntity" bindet die Klasse fest an Hibernate
    public class GuestSession extends PanacheEntity {
        // ...
    }
    ```

*   **Version 2: Technologie-agnostisch**
    Der Service ruft lediglich Methoden wie `repository.save()` auf. Es ist dem Service unbekannt, ob das Repository die Daten in einer SQL-Datenbank, einer Textdatei oder einer Cloud-Datenbank speichert.

    *Listing 14: Unabhängigkeit in Version 2*
    ```java
    // Service kennt nur das Interface, nicht die Implementierung
    @Inject GuestSessionRepository repository;
    
    public void saveSession(GuestSession session) {
        // Ob SQL, NoSQL oder File - dem Service ist es egal
        repository.persist(session);
    }
    ```

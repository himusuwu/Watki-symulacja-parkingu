# Wątki - symulacja parkingu

## O projekcie
Ten projekt zawiera prostą symulację parkingu napisaną w Javie.
Program pokazuje działanie wątków i synchronizacji przy równoczesnym wjeżdżaniu i wyjeżdżaniu samochodów.

Główne cele ćwiczenia:
- praca z wątkami,
- koordynacja dostępu do wspólnego zasobu (miejsca parkingowe),
- obserwacja przebiegu symulacji w konsoli.

## Struktura projektu
- `ParkingSimulator.java` - punkt startowy aplikacji; uruchamia symulację,
- `Parking.java` - logika parkingu i zarządzanie miejscami,
- `Car.java` - model samochodu biorącego udział w symulacji,
- `build/` - katalog na skompilowane klasy.

## Kompilacja i uruchomienie
W katalogu projektu uruchom:

```bash
javac -d build ParkingSimulator.java
java -cp build ParkingSimulator
```

## Co robi program
Program uruchamia 20 wątków samochodów (`Car-01` ... `Car-20`).
Każdy samochód:
- czeka losowo od 0 do 2999 ms, zanim spróbuje wjechać,
- zgłasza chęć wjazdu i czeka na wolne miejsce,
- po wjechaniu parkuje od 2000 do 4999 ms,
- wyjeżdża i zwalnia miejsce.

Parking ma 3 poziomy po 5 miejsc (łącznie 15 miejsc).
Dostęp do miejsc jest kontrolowany przez semafor z włączoną kolejką sprawiedliwą (`new Semaphore(15, true)`), więc gdy parking jest pełny, kolejne auta czekają na zwolnienie miejsca.

Po każdym wjeździe i wyjeździe wypisywany jest aktualny stan parkingu.
Po zakończeniu wszystkich wątków program drukuje statystyki symulacji (czas trwania, liczba obsłużonych aut, liczba wolnych miejsc).

## Wymagania
- Java JDK (zalecana wersja 8 lub nowsza),
- terminal lub IDE (np. VS Code, IntelliJ).
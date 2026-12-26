[//]: # (// logowanie i przyspieszyc proces minimum 5/6k na sekunde save , 200mb na heapie)

[//]: # (// przed optymalizacja)

[//]: # (// na starcie zajmuje to okolo 55s 54.9/55.6s/57.5s)

[//]: # (//    - 10000 lines | batch 6265 ms | heap 77 mb)

[//]: # (// - 20000 lines | batch 5744 ms | heap 68 mb)

[//]: # (// - 30000 lines | batch 5694 ms | heap 94 mb)

[//]: # (// - 40000 lines | batch 5668 ms | heap 107 mb)

[//]: # (// - 50000 lines | batch 5685 ms | heap 112 mb)

[//]: # (// - 60000 lines | batch 5676 ms | heap 181 mb)

[//]: # (// - 70000 lines | batch 5551 ms | heap 81 mb)

[//]: # (// - 80000 lines | batch 5475 ms | heap 148 mb)

[//]: # (// - 90000 lines | batch 5505 ms | heap 220 mb)

[//]: # (// - 100000 lines | batch 5546 ms | heap 125 mb)

[//]: # ()
[//]: # (    // optimize 1st step - added batch size 1000 and)

[//]: # (//    @GeneratedValue&#40;strategy = GenerationType.SEQUENCE, generator = "kid_seq"&#41;)

[//]: # (//    @SequenceGenerator&#40;name = "kid_seq", sequenceName = "kid_seq", allocationSize = 1000&#41;)

[//]: # (//    Report: 8.5s)

[//]: # (//     - 10000 lines | batch 270 ms | heap 46 mb)

[//]: # (// - 20000 lines | batch 195 ms | heap 48 mb)

[//]: # (// - 30000 lines | batch 161 ms | heap 52 mb)

[//]: # (// - 40000 lines | batch 152 ms | heap 57 mb)

[//]: # (// - 50000 lines | batch 149 ms | heap 63 mb)

[//]: # (// - 60000 lines | batch 150 ms | heap 73 mb)

[//]: # (// - 70000 lines | batch 139 ms | heap 76 mb)

[//]: # (// - 80000 lines | batch 150 ms | heap 82 mb)

[//]: # (// - 90000 lines | batch 141 ms | heap 95 mb)

[//]: # (// - 100000 lines | batch 156 ms | heap 90 mb)

[//]: # ()
[//]: # (    // sprobuj stop watcha w kontrolerze dla dokladniejszego testu i sprwadzic - aktualnie okolo 6s ucieka w ostatnim commcie transakcyjnym &#40;chyba&#41;)

[//]: # (// Controller pokazuje stopwatcha - prawie 1:1 z postmanem)

[//]: # ()
[//]: # (    // JDBC TEMPLATE BATCH)

[//]: # (    // batch size 5k - 3s ~55mb heapa)

[//]: # (    // batch size 10k - 2.66s - ~60mb heapa)

[//]: # (    // FILE SIZE 1M)

[//]: # (    // batch size 10k - 22s - ~ 150mb heapa)

[//]: # ()
[//]: # (    // LOAD DATA LOCAL INFILE)

[//]: # (    // 900k size - 3.30s - okolo 284tys/s na i7 12700 PC)

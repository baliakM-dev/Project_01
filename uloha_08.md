## Úloha č. 8: State Pattern: Pre robustnú správu stavov objednávky.

**Kontext (Prečo to potrebujeme?)::**

Logika prechodu medzi stavmi objednávky sa môže skomplikovať. Napríklad, zrušiť (cancel) sa dá len objednávka v stave
NEW alebo IN_PROGRESS. Doručiť (deliver) sa dá len objednávka v stave SHIPPED. Písať tieto pravidlá do OrderServiceImpl
pomocou if/else alebo switch je neprehľadné a porušuje Open-Closed princíp.

**Návrh Riešenia:**
Vytvoríme samostatnú triedu pre každý stav. Každá trieda bude obsahovať logiku platnú pre daný stav.

> 1. Vytvorte rozhranie OrderState s metódami ako next(Order order), cancel(Order order).
> 2. Vytvorte konkrétne stavy:
> > - NewOrderState: Metóda next() zmení stav objednávky na IN_PROGRESS. Metóda cancel() zmení stav na CANCELED.
> > - InProgressState: Metóda next() zmení stav na SHIPPED.
> > - ShippedState: Metóda next() zmení stav na DELIVERED. Metóda cancel() hodí výnimku (odoslanú objednávku už nemožno
      zrušiť).
> 3. Upravte Order:
> > - Order bude mať atribút private OrderState currentState. Pri vytvorení sa nastaví na new NewOrderState().
> > - Ak type je "food", zavolajte konštruktor new Food(...) a vráťte novú inštanciu. Parametre objemVMl budete
      ignorovať.
> > - Metódy ako order.prejdiNaDalsiStav() alebo order.zrus() už nebudú obsahovať logiku, iba zavolajú
      currentState.next(this) alebo currentState.cancel(this).
      type).
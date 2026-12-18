// Java_dev_pulsar_home_VrEngineNative_stop6Dof @ 0x0013aa18

void Java_dev_pulsar_home_VrEngineNative_stop6Dof(void)

{
  long lVar1;
  long lVar2;
  long lVar3;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine != 0) {
    lVar2 = *(long *)(ph::gEngine + 0x1e8);
    if ((lVar2 != 0) && (lVar3 = *(long *)(ph::gEngine + 0x1d8), lVar3 != 0)) {
      if (*(char *)(ph::gEngine + 0x1a9) != '\0') {
        (**(code **)(lVar3 + 0x50))();
        (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x58))(*(undefined8 *)(lVar1 + 0x1e8));
        lVar3 = *(long *)(lVar1 + 0x1d8);
        lVar2 = *(long *)(lVar1 + 0x1e8);
      }
      (**(code **)(lVar3 + 0x28))(lVar2);
      (**(code **)(*(long *)(lVar1 + 0x1d8) + 0xa8))();
      *(undefined8 *)(lVar1 + 0x1e8) = 0;
    }
    *(undefined1 *)(lVar1 + 0x1a9) = 0;
    *(undefined1 *)(lVar1 + 0x2a34) = 0;
  }
  return;
}



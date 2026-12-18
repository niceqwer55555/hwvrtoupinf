// Java_dev_pulsar_home_VrEngineNative_stop6Dof @ 0x001479e8

void Java_dev_pulsar_home_VrEngineNative_stop6Dof(void)

{
  long lVar1;
  long lVar2;
  long lVar3;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine != 0) {
    lVar2 = *(long *)(ph::gEngine + 0x6a8);
    if ((lVar2 != 0) && (lVar3 = *(long *)(ph::gEngine + 0x698), lVar3 != 0)) {
      if (*(char *)(ph::gEngine + 0x669) != '\0') {
        (**(code **)(lVar3 + 0x50))();
        (**(code **)(*(long *)(lVar1 + 0x698) + 0x58))(*(undefined8 *)(lVar1 + 0x6a8));
        lVar3 = *(long *)(lVar1 + 0x698);
        lVar2 = *(long *)(lVar1 + 0x6a8);
      }
      (**(code **)(lVar3 + 0x28))(lVar2);
      (**(code **)(*(long *)(lVar1 + 0x698) + 0xa8))();
      *(undefined8 *)(lVar1 + 0x6a8) = 0;
    }
    *(undefined1 *)(lVar1 + 0x669) = 0;
    *(undefined1 *)(lVar1 + 0x2ef4) = 0;
  }
  return;
}



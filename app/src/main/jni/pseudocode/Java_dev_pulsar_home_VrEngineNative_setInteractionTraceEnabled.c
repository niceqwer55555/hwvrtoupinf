// Java_dev_pulsar_home_VrEngineNative_setInteractionTraceEnabled @ 0x00145ab4

void Java_dev_pulsar_home_VrEngineNative_setInteractionTraceEnabled
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  ulong uVar1;
  long lVar2;
  long lVar3;
  undefined8 *puVar4;
  undefined8 uVar5;
  undefined8 *puVar6;
  long lVar7;
  ulong uVar8;
  byte *pbVar9;
  undefined8 *puVar10;
  byte *pbVar11;
  byte *pbVar12;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar3 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x3e58) = param_3 == '\x01';
  if (param_3 == '\x01') goto LAB_00145c44;
  puVar4 = *(undefined8 **)(lVar3 + 0x3e68);
  puVar6 = *(undefined8 **)(lVar3 + 0x3e70);
  if (puVar6 == puVar4) {
    puVar6 = puVar4;
  }
  else {
    uVar8 = *(ulong *)(lVar3 + 16000);
    uVar1 = *(long *)(lVar3 + 0x3e88) + uVar8;
    puVar10 = puVar4 + uVar8 / 0xaa;
    pbVar9 = (byte *)*puVar10;
    pbVar12 = pbVar9 + (uVar8 % 0xaa) * 0x18;
    pbVar11 = (byte *)(puVar4[uVar1 / 0xaa] + (uVar1 % 0xaa) * 0x18);
    if (pbVar12 != pbVar11) {
      do {
        if ((*pbVar12 & 1) != 0) {
          operator_delete(*(void **)(pbVar12 + 0x10));
          pbVar9 = (byte *)*puVar10;
        }
        pbVar12 = pbVar12 + 0x18;
        if ((long)pbVar12 - (long)pbVar9 == 0xff0) {
          puVar10 = puVar10 + 1;
          pbVar9 = (byte *)*puVar10;
          pbVar12 = pbVar9;
        }
      } while (pbVar12 != pbVar11);
      puVar4 = *(undefined8 **)(lVar3 + 0x3e68);
      puVar6 = *(undefined8 **)(lVar3 + 0x3e70);
    }
  }
  *(undefined8 *)(lVar3 + 0x3e88) = 0;
  lVar7 = (long)puVar6 - (long)puVar4;
  while (uVar1 = lVar7 >> 3, 2 < uVar1) {
    operator_delete((void *)*puVar4);
    puVar4 = (undefined8 *)(*(long *)(lVar3 + 0x3e68) + 8);
    *(undefined8 **)(lVar3 + 0x3e68) = puVar4;
    lVar7 = *(long *)(lVar3 + 0x3e70) - (long)puVar4;
  }
  if (uVar1 == 1) {
    uVar5 = 0x55;
LAB_00145c34:
    *(undefined8 *)(lVar3 + 16000) = uVar5;
  }
  else if (uVar1 == 2) {
    uVar5 = 0xaa;
    goto LAB_00145c34;
  }
  *(undefined8 *)(ph::gEngine + 0x3e94) = 0;
LAB_00145c44:
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  return;
}



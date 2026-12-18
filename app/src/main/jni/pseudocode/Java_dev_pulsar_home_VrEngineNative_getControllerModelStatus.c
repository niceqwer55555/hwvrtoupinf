// Java_dev_pulsar_home_VrEngineNative_getControllerModelStatus @ 0x001471bc

undefined8 Java_dev_pulsar_home_VrEngineNative_getControllerModelStatus(long *param_1)

{
  undefined *puVar1;
  undefined *puVar2;
  undefined *puVar3;
  undefined *puVar4;
  undefined *puVar5;
  long lVar6;
  undefined8 uVar7;
  ulong uVar8;
  ulong uVar9;
  uint uVar10;
  int *piVar11;
  int *piVar12;
  undefined *puVar13;
  uint uVar14;
  int *piVar15;
  int *piVar16;
  int *piVar17;
  undefined *puVar18;
  char acStack_240 [512];
  
  lVar6 = ph::gEngine;
  if (ph::gEngine == 0) {
                    /* WARNING: Could not recover jumptable at 0x00147254. Too many branches */
                    /* WARNING: Treating indirect jump as call */
    uVar7 = (**(code **)(*param_1 + 0x538))(param_1,&UNK_0012140a);
    return uVar7;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  piVar12 = *(int **)(ph::gEngine + 0x200);
  piVar11 = *(int **)(ph::gEngine + 0x208);
  if (piVar12 == piVar11) {
    piVar16 = (int *)0x0;
  }
  else {
    piVar16 = piVar12;
    do {
      if ((*piVar16 == 1) && (piVar16[2] != 0)) goto LAB_00147278;
      piVar16 = piVar16 + 0xc;
    } while (piVar16 != piVar11);
    piVar16 = (int *)0x0;
LAB_00147278:
    do {
      if ((*piVar12 == 2) && (piVar12[2] != 0)) goto LAB_0014728c;
      piVar12 = piVar12 + 0xc;
    } while (piVar12 != piVar11);
  }
  piVar12 = (int *)0x0;
LAB_0014728c:
  piVar11 = *(int **)(ph::gEngine + 0x2e0);
  piVar17 = *(int **)(ph::gEngine + 0x2e8);
  if (piVar11 == piVar17) {
    piVar15 = (int *)0x0;
  }
  else {
    piVar15 = piVar11;
    do {
      if ((*piVar15 == 1) && (piVar15[2] != 0)) goto LAB_001472e8;
      piVar15 = piVar15 + 0xc;
    } while (piVar15 != piVar17);
    piVar15 = (int *)0x0;
LAB_001472e8:
    do {
      if ((*piVar11 == 2) && (piVar11[2] != 0)) goto LAB_001472fc;
      piVar11 = piVar11 + 0xc;
    } while (piVar11 != piVar17);
  }
  piVar11 = (int *)0x0;
LAB_001472fc:
  puVar1 = &UNK_0012a4ba;
  if (*(char *)(ph::gEngine + 0x1d8) != '\0') {
    puVar1 = &DAT_001200ac;
  }
  if (piVar16 == (int *)0x0) {
    uVar8 = 0;
  }
  else {
    uVar8 = (ulong)(uint)piVar16[2] / 3;
  }
  if (piVar12 == (int *)0x0) {
    uVar9 = 0;
  }
  else {
    uVar9 = (ulong)(uint)piVar12[2] / 3;
  }
  puVar13 = &DAT_001200ac;
  if ((*(char *)(ph::gEngine + 0x43c) == '\0') &&
     (puVar13 = &UNK_00129e17, *(long *)(ph::gEngine + 0x3f0) != *(long *)(ph::gEngine + 0x3f8))) {
    puVar13 = &DAT_0011e45c;
  }
  puVar2 = &UNK_0012a4ba;
  if (*(char *)(ph::gEngine + 0x2b8) != '\0') {
    puVar2 = &DAT_001200ac;
  }
  uVar14 = 0;
  if (piVar15 != (int *)0x0) {
    uVar14 = (uint)piVar15[2] / 3;
  }
  uVar10 = 0;
  if (piVar11 != (int *)0x0) {
    uVar10 = (uint)piVar11[2] / 3;
  }
  if (*(char *)(ph::gEngine + 0x43d) == '\0') {
    puVar18 = &UNK_00129e17;
    if (*(long *)(ph::gEngine + 0x408) != *(long *)(ph::gEngine + 0x410)) {
      puVar18 = &DAT_0011e45c;
    }
  }
  else {
    puVar18 = &DAT_001200ac;
  }
  puVar3 = &DAT_0012122c;
  if (*(char *)(ph::gEngine + 0x440) != '\0') {
    puVar3 = &DAT_00120d0f;
  }
  puVar4 = &DAT_0012122c;
  if (*(char *)(ph::gEngine + 0x480) != '\0') {
    puVar4 = &DAT_00120d0f;
  }
  puVar5 = &DAT_00120d19;
  if (*(char *)(ph::gEngine + 0x4c0) != '\0') {
    puVar5 = &DAT_0012a19f;
  }
  snprintf(acStack_240,0x200,&DAT_0011eb46,puVar1,
           *(long *)(ph::gEngine + 0x220) - *(long *)(ph::gEngine + 0x218) >> 5,
           (ulong)(*(long *)(ph::gEngine + 0x238) - *(long *)(ph::gEngine + 0x230) >> 1) / 3,uVar8,
           uVar9,puVar13,puVar2,*(long *)(ph::gEngine + 0x300) - *(long *)(ph::gEngine + 0x2f8) >> 5
           ,(ulong)(*(long *)(ph::gEngine + 0x318) - *(long *)(ph::gEngine + 0x310) >> 1) / 3,uVar14
           ,uVar10,puVar18,puVar3,puVar4,puVar5);
                    /* try { // try from 001474dc to 001474e3 has its CatchHandler @ 0014750c */
  uVar7 = (**(code **)(*param_1 + 0x538))(param_1,acStack_240);
  std::__ndk1::mutex::unlock((mutex *)(lVar6 + 0x2f10));
  return uVar7;
}



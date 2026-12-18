// Java_dev_pulsar_home_VrEngineNative_setHudButtonRects @ 0x00145558

void Java_dev_pulsar_home_VrEngineNative_setHudButtonRects
               (long *param_1,undefined8 param_2,long param_3)

{
  ulong uVar1;
  uint uVar2;
  bool bVar3;
  int iVar4;
  undefined8 *puVar5;
  undefined8 *puVar6;
  long lVar7;
  int iVar8;
  void *pvVar9;
  undefined8 *puVar10;
  void *pvVar11;
  undefined8 *puVar12;
  ulong uVar13;
  ulong uVar14;
  ulong uVar15;
  long lVar16;
  undefined8 uVar17;
  undefined8 uVar18;
  undefined8 *local_78;
  undefined8 *local_68;
  
  if (ph::gEngine == 0) {
    return;
  }
  local_78 = (undefined8 *)0x0;
  local_68 = (undefined8 *)0x0;
  if (param_3 != 0) {
                    /* try { // try from 00145598 to 001455a7 has its CatchHandler @ 00145794 */
    iVar8 = (**(code **)(*param_1 + 0x558))(param_1,param_3);
    iVar4 = iVar8 + 3;
    if (-1 < iVar8) {
      iVar4 = iVar8;
    }
    if (iVar8 - 4U < 0x100) {
      uVar2 = iVar4 >> 2;
      uVar15 = (ulong)uVar2;
                    /* try { // try from 001455c8 to 001455cf has its CatchHandler @ 0014578c */
      pvVar9 = operator_new((ulong)(uVar2 << 4));
      memset(pvVar9,0,(ulong)(uVar2 << 4));
                    /* try { // try from 001455f0 to 0014560b has its CatchHandler @ 00145790 */
      (**(code **)(*param_1 + 0x668))(param_1,param_3,0,uVar2 << 2,pvVar9);
      puVar10 = operator_new(uVar15 << 4);
      local_68 = puVar10 + uVar15 * 2;
      uVar14 = 0;
      local_78 = puVar10;
      do {
        puVar5 = (undefined8 *)((long)pvVar9 + uVar14 * 0x10);
        uVar18 = puVar5[1];
        uVar17 = *puVar5;
        if (puVar10 < local_68) {
          puVar10[1] = uVar18;
          *puVar10 = uVar17;
          puVar5 = puVar10;
        }
        else {
          lVar16 = (long)puVar10 - (long)local_78 >> 4;
          uVar1 = lVar16 + 1;
          if (uVar1 >> 0x3c != 0) {
                    /* try { // try from 00145780 to 0014578b has its CatchHandler @ 001457a4 */
            std::__ndk1::vector<ph::UiUvRect,std::__ndk1::allocator<ph::UiUvRect>>::
            __throw_length_error_abi_ne180000_();
LAB_00145788:
                    /* WARNING: Subroutine does not return */
            std::__throw_bad_array_new_length_abi_ne180000_();
          }
          uVar13 = (long)local_68 - (long)local_78 >> 3;
          if (uVar13 <= uVar1) {
            uVar13 = uVar1;
          }
          if (0x7fffffffffffffef < (ulong)((long)local_68 - (long)local_78)) {
            uVar13 = 0xfffffffffffffff;
          }
          if (uVar13 == 0) {
            pvVar11 = (void *)0x0;
          }
          else {
            if (uVar13 >> 0x3c != 0) goto LAB_00145788;
                    /* try { // try from 00145694 to 00145697 has its CatchHandler @ 001457a0 */
            pvVar11 = operator_new(uVar13 << 4);
          }
          puVar5 = (undefined8 *)((long)pvVar11 + lVar16 * 0x10);
          local_68 = (undefined8 *)((long)pvVar11 + uVar13 * 0x10);
          puVar5[1] = uVar18;
          *puVar5 = uVar17;
          puVar12 = puVar5;
          if (puVar10 == local_78) {
            local_78 = puVar5;
          }
          else {
            do {
              puVar6 = puVar10 + -1;
              uVar17 = puVar10[-2];
              puVar10 = puVar10 + -2;
              puVar12[-1] = *puVar6;
              puVar12[-2] = uVar17;
              puVar12 = puVar12 + -2;
            } while (puVar10 != local_78);
            bVar3 = local_78 == (undefined8 *)0x0;
            puVar10 = local_78;
            local_78 = puVar12;
            if (bVar3) goto LAB_00145630;
          }
          operator_delete(puVar10);
        }
LAB_00145630:
        puVar10 = puVar5 + 2;
        uVar14 = uVar14 + 1;
      } while (uVar14 != uVar15);
      operator_delete(pvVar9);
      goto LAB_00145710;
    }
  }
  puVar10 = (undefined8 *)0x0;
LAB_00145710:
  lVar16 = ph::gEngine;
                    /* try { // try from 00145718 to 0014571f has its CatchHandler @ 00145798 */
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar7 = ph::gEngine;
  pvVar9 = *(void **)(ph::gEngine + 0x3c20);
  if (pvVar9 != (void *)0x0) {
    *(void **)(ph::gEngine + 0x3c28) = pvVar9;
    operator_delete(pvVar9);
    *(undefined8 *)(lVar7 + 0x3c20) = 0;
    *(undefined8 *)(lVar7 + 0x3c28) = 0;
    *(undefined8 *)(lVar7 + 0x3c30) = 0;
  }
  *(undefined8 **)(lVar7 + 0x3c28) = puVar10;
  *(undefined8 **)(lVar7 + 0x3c20) = local_78;
  *(undefined8 **)(lVar7 + 0x3c30) = local_68;
  std::__ndk1::mutex::unlock((mutex *)(lVar16 + 0x2f10));
  return;
}



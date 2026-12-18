// Java_dev_pulsar_home_VrEngineNative_loadControllerMesh @ 0x00146b00

undefined8
Java_dev_pulsar_home_VrEngineNative_loadControllerMesh
          (long *param_1,undefined8 param_2,uint param_3,uint param_4,long param_5)

{
  long lVar1;
  long lVar2;
  uint uVar3;
  undefined8 uVar4;
  uchar *__s;
  void *pvVar5;
  long lVar6;
  ulong uVar7;
  ulong uVar8;
  ulong uVar9;
  uint local_d0;
  undefined4 uStack_cc;
  undefined4 uStack_c8;
  undefined4 uStack_c4;
  undefined8 local_c0;
  undefined8 uStack_b8;
  undefined8 local_b0;
  void *local_a8;
  void *pvStack_a0;
  undefined8 uStack_98;
  void *local_90;
  void *pvStack_88;
  undefined8 local_80;
  void *pvStack_78;
  void *local_70;
  undefined8 local_68;
  
  uVar4 = 0;
  if (((param_5 != 0) && ((param_4 | param_3) < 2)) && (ph::gEngine != 0)) {
    uVar9 = (ulong)param_3;
    uVar8 = (ulong)param_4;
    uVar3 = (**(code **)(*param_1 + 0x558))(param_1,param_5);
    if ((int)uVar3 < 0x38) {
      uVar4 = 0;
    }
    else {
      uVar7 = (ulong)uVar3;
      __s = operator_new(uVar7);
      memset(__s,0,uVar7);
                    /* try { // try from 00146ba4 to 00146bb7 has its CatchHandler @ 00146de0 */
      (**(code **)(*param_1 + 0x640))(param_1,param_5,0,uVar3,__s);
      local_d0 = local_d0 & 0xffffff00;
      uStack_cc = 0;
      uStack_c8 = 0;
      uStack_c4 = 0x3f800000;
      uStack_b8 = 0;
      local_c0 = 0;
      local_a8 = (void *)0x0;
      local_b0 = 0;
      uStack_98 = 0;
      pvStack_a0 = (void *)0x0;
      pvStack_88 = (void *)0x0;
      local_90 = (void *)0x0;
      pvStack_78 = (void *)0x0;
      local_80 = 0;
      local_68 = 0;
      local_70 = (void *)0x0;
                    /* try { // try from 00146bd8 to 00146be7 has its CatchHandler @ 00146dd0 */
      uVar7 = ph::ControllerMeshData::parse((ControllerMeshData *)&local_d0,__s,uVar7);
      lVar1 = ph::gEngine;
      if ((uVar7 & 1) == 0) {
        uVar4 = 0;
      }
      else {
                    /* try { // try from 00146bf4 to 00146bfb has its CatchHandler @ 00146dcc */
        std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
        lVar2 = ph::gEngine;
        lVar6 = ph::gEngine + uVar9 * 0xe0 + uVar8 * 0x70;
        pvVar5 = *(void **)(lVar6 + 0x200);
        *(undefined8 *)(lVar6 + 0x1f8) = local_b0;
        *(ulong *)(lVar6 + 0x1e0) = CONCAT44(uStack_c4,uStack_c8);
        *(ulong *)(lVar6 + 0x1d8) = CONCAT44(uStack_cc,local_d0);
        *(undefined8 *)(lVar6 + 0x1f0) = uStack_b8;
        *(undefined8 *)(lVar6 + 0x1e8) = local_c0;
        if (pvVar5 != (void *)0x0) {
          *(void **)(lVar2 + uVar9 * 0xe0 + uVar8 * 0x70 + 0x208) = pvVar5;
          operator_delete(pvVar5);
          *(undefined8 *)(lVar6 + 0x200) = 0;
          *(undefined8 *)(lVar6 + 0x208) = 0;
          *(undefined8 *)(lVar6 + 0x210) = 0;
        }
        *(void **)(lVar6 + 0x208) = pvStack_a0;
        *(undefined8 *)(lVar6 + 0x200) = local_a8;
        lVar6 = lVar2 + uVar9 * 0xe0 + uVar8 * 0x70;
        *(undefined8 *)(lVar6 + 0x210) = uStack_98;
        local_a8 = (void *)0x0;
        pvStack_a0 = (void *)0x0;
        uStack_98 = 0;
        pvVar5 = *(void **)(lVar6 + 0x218);
        if (pvVar5 != (void *)0x0) {
          *(void **)(lVar2 + uVar9 * 0xe0 + uVar8 * 0x70 + 0x220) = pvVar5;
          operator_delete(pvVar5);
          *(undefined8 *)(lVar6 + 0x218) = 0;
          *(undefined8 *)(lVar6 + 0x220) = 0;
          *(undefined8 *)(lVar6 + 0x228) = 0;
        }
        *(void **)(lVar6 + 0x220) = pvStack_88;
        *(undefined8 *)(lVar6 + 0x218) = local_90;
        lVar6 = lVar2 + uVar9 * 0xe0 + uVar8 * 0x70;
        *(undefined8 *)(lVar6 + 0x228) = local_80;
        local_90 = (void *)0x0;
        pvStack_88 = (void *)0x0;
        local_80 = 0;
        pvVar5 = *(void **)(lVar6 + 0x230);
        if (pvVar5 != (void *)0x0) {
          *(void **)(lVar2 + uVar9 * 0xe0 + uVar8 * 0x70 + 0x238) = pvVar5;
          operator_delete(pvVar5);
          *(undefined8 *)(lVar6 + 0x230) = 0;
          *(undefined8 *)(lVar6 + 0x238) = 0;
          *(undefined8 *)(lVar6 + 0x240) = 0;
        }
        *(void **)(lVar6 + 0x238) = local_70;
        *(undefined8 *)(lVar6 + 0x230) = pvStack_78;
        *(undefined8 *)(lVar2 + uVar9 * 0xe0 + uVar8 * 0x70 + 0x240) = local_68;
        pvStack_78 = (void *)0x0;
        local_70 = (void *)0x0;
        local_68 = 0;
        uVar4 = 1;
        *(undefined1 *)(ph::gEngine + uVar9 * 2 + uVar8 + 0x398) = 1;
        std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
      }
      if (pvStack_78 != (void *)0x0) {
        local_70 = pvStack_78;
        operator_delete(pvStack_78);
      }
      if (local_90 != (void *)0x0) {
        pvStack_88 = local_90;
        operator_delete(local_90);
      }
      if (local_a8 != (void *)0x0) {
        pvStack_a0 = local_a8;
        operator_delete(local_a8);
      }
      operator_delete(__s);
    }
  }
  return uVar4;
}



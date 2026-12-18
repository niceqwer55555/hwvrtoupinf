// Java_dev_pulsar_home_VrEngineNative_endExternalSession @ 0x00145884

void Java_dev_pulsar_home_VrEngineNative_endExternalSession(void)

{
  undefined1 *puVar1;
  int iVar2;
  uint uVar3;
  long lVar4;
  long lVar5;
  long lVar6;
  
  lVar4 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar5 = ph::gEngine;
  puVar1 = (undefined1 *)(ph::gEngine + 0x3310);
  iVar2 = *(int *)(ph::gEngine + 0x332c);
  uVar3 = *(uint *)(ph::gEngine + 0x3c04);
  *(undefined8 *)(ph::gEngine + 0x3320) = 0;
  *(undefined8 *)(lVar5 + 0x3318) = 0;
  *(int *)(lVar5 + 0x332c) = iVar2 + 1;
  *(undefined4 *)(lVar5 + 0x3328) = 0;
  *puVar1 = 0;
  *(undefined1 *)(lVar5 + 0x3368) = 0;
  *(undefined8 *)(lVar5 + 0x3370) = 0;
  *(undefined1 *)(lVar5 + 0x3398) = 0;
  *(undefined8 *)(lVar5 + 0x33a0) = 0;
  if (uVar3 < 5) {
    lVar6 = lVar5 + (ulong)uVar3 * 0x78;
    *(undefined2 *)(lVar6 + 0x2fa1) = 0;
    *(undefined4 *)(lVar6 + 0x2fa4) = 0xffffffff;
  }
  *(undefined2 *)(lVar5 + 0x3c08) = 0;
  *(undefined4 *)(lVar5 + 0x3c4f) = 0;
  *(undefined1 *)(lVar5 + 0x3c0a) = 0;
  *(undefined4 *)(lVar5 + 0x3c0c) = 0xffffffff;
  *(undefined8 *)(lVar5 + 0x3c00) = 0xffffffffffffffff;
  *(undefined4 *)(lVar5 + 0x3c3c) = 0xffffffff;
  *(undefined4 *)(lVar5 + 0x3c54) = 0xffffffff;
  *(undefined4 *)(lVar5 + 0x3c68) = 0xffffffff;
  *(undefined8 *)(lVar5 + 0x3c40) = 0x3f0000003f000000;
  *(undefined8 *)(lVar5 + 0x3c58) = 0x3f0000003f000000;
  *(undefined2 *)(lVar5 + 0x3c38) = 0;
  *(undefined8 *)(lVar5 + 0x3c74) = 0;
  *(undefined8 *)(lVar5 + 0x3c6c) = 0x3f0000003f000000;
  *(undefined8 *)(lVar5 + 0x3c8c) = 0;
  *(undefined8 *)(lVar5 + 0x3c84) = 0x3f0000003f000000;
  *(undefined8 *)(lVar5 + 0x3c7c) = 0xffffffff00000000;
  *(undefined1 *)(lVar5 + 0x3c3a) = 0;
  *(undefined8 *)(lVar5 + 0x3c48) = 0;
  *(undefined8 *)(lVar5 + 0x3c60) = 0;
  *(undefined4 *)(lVar5 + 0x3c94) = 0;
  *(undefined2 *)(lVar5 + 0x3d00) = 0;
  *(undefined8 *)(lVar5 + 0x3e94) = 0;
  *(undefined1 *)(lVar5 + 0x3d18) = 0;
  *(undefined4 *)(lVar5 + 0x330c) = 0;
  *(undefined1 *)(lVar5 + 0x32f8) = 0;
  *(undefined8 *)(lVar5 + 0x3cc8) = 0;
  *(undefined8 *)(lVar5 + 0x3cc0) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar4 + 0x2f10));
  return;
}



// Java_dev_pulsar_home_VrEngineNative_getWindowTexture @ 0x00144ccc

undefined4
Java_dev_pulsar_home_VrEngineNative_getWindowTexture
          (undefined8 param_1,undefined8 param_2,uint param_3)

{
  undefined4 uVar1;
  
  uVar1 = 0;
  if ((param_3 < 5) && (ph::gEngine != 0)) {
    uVar1 = *(undefined4 *)(ph::gEngine + (ulong)param_3 * 0x78 + 0x2f3c);
  }
  return uVar1;
}



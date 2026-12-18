// Java_dev_pulsar_home_VrEngineNative_loadControllerTexture @ 0x00146df4

undefined8
Java_dev_pulsar_home_VrEngineNative_loadControllerTexture
          (long *param_1,undefined8 param_2,uint param_3,uint param_4,uint param_5,long param_6)

{
  long lVar1;
  long lVar2;
  int iVar3;
  undefined8 uVar4;
  void *__s;
  void *pvVar5;
  long lVar6;
  long lVar7;
  long lVar8;
  void *unaff_x19;
  ulong __n;
  ulong uVar9;
  
  uVar4 = 0;
  if ((((param_6 != 0) && (0 < (int)param_5)) && (0 < (int)param_4)) &&
     ((param_3 < 2 && (ph::gEngine != 0)))) {
    uVar9 = (ulong)param_3;
    __n = (ulong)param_4 * (ulong)param_5 * 4;
    iVar3 = (**(code **)(*param_1 + 0x558))(param_1,param_6);
    if ((ulong)(long)iVar3 < __n) {
      uVar4 = 0;
    }
    else {
      if (((ulong)param_4 * (ulong)param_5 & 0x3fffffffffffffff) >> 0x3d != 0) {
                    /* try { // try from 00146f7c to 00146f83 has its CatchHandler @ 00146f94 */
        uVar4 = std::__ndk1::vector<unsigned_char,std::__ndk1::allocator<unsigned_char>>::
                __throw_length_error_abi_ne180000_();
                    /* catch() { ... } // from try @ 00146ed0 with catch @ 00146f84 */
                    /* catch() { ... } // from try @ 00146eb4 with catch @ 00146f88 */
        operator_delete(unaff_x19);
                    /* WARNING: Subroutine does not return */
        _Unwind_Resume(uVar4);
      }
                    /* try { // try from 00146e90 to 00146e97 has its CatchHandler @ 00146f94 */
      __s = operator_new(__n);
      memset(__s,0,__n);
                    /* try { // try from 00146eb4 to 00146ec7 has its CatchHandler @ 00146f88 */
      (**(code **)(*param_1 + 0x640))(param_1,param_6,0,__n & 0xffffffff,__s);
      lVar2 = ph::gEngine;
                    /* try { // try from 00146ed0 to 00146ed7 has its CatchHandler @ 00146f84 */
      std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
      lVar8 = ph::gEngine;
      lVar6 = ph::gEngine + uVar9 * 0x18;
      pvVar5 = *(void **)(lVar6 + 0x3f0);
      if (pvVar5 == (void *)0x0) {
        lVar7 = ph::gEngine;
      }
      else {
        *(void **)(ph::gEngine + uVar9 * 0x18 + 0x3f8) = pvVar5;
        operator_delete(pvVar5);
        *(undefined8 *)(lVar6 + 0x3f0) = 0;
        *(undefined8 *)(lVar6 + 0x3f8) = 0;
        lVar7 = ph::gEngine;
        *(undefined8 *)(lVar6 + 0x400) = 0;
      }
      lVar1 = lVar7 + uVar9 * 4;
      lVar8 = lVar8 + uVar9 * 0x18;
      *(uint *)(lVar1 + 0x420) = param_4;
      *(uint *)(lVar1 + 0x428) = param_5;
      *(undefined8 *)(lVar6 + 0x3f0) = __s;
      *(void **)(lVar8 + 0x400) = (void *)((long)__s + __n);
      *(void **)(lVar8 + 0x3f8) = (void *)((long)__s + __n);
      *(undefined1 *)(lVar7 + uVar9 + 0x430) = 1;
      std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
      uVar4 = 1;
    }
  }
  return uVar4;
}



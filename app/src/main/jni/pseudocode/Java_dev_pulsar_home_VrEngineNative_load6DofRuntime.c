// Java_dev_pulsar_home_VrEngineNative_load6DofRuntime @ 0x0013a550

void Java_dev_pulsar_home_VrEngineNative_load6DofRuntime
               (long *param_1,undefined8 param_2,long param_3)

{
  char *__s;
  long lVar1;
  char *pcVar2;
  size_t __n;
  void *__dest;
  ulong local_78;
  size_t local_70;
  void *local_68;
  
  if ((param_3 == 0) || (ph::gEngine == 0)) {
                    /* WARNING: Could not recover jumptable at 0x0013a618. Too many branches */
                    /* WARNING: Treating indirect jump as call */
    (**(code **)(*param_1 + 0x538))(param_1,&UNK_0011faaf);
    return;
  }
  pcVar2 = (char *)(**(code **)(*param_1 + 0x548))(param_1,param_3,0);
  lVar1 = ph::gEngine;
  __s = "";
  if (pcVar2 != (char *)0x0) {
    __s = pcVar2;
  }
  __n = strlen(__s);
  if (0xffffffffffffffef < __n) {
                    /* WARNING: Subroutine does not return */
    std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>::
    __throw_length_error_abi_ne180000_();
  }
  if (__n < 0x17) {
    __dest = (void *)((ulong)&local_78 | 1);
    local_78 = CONCAT71(local_78._1_7_,(char)((int)__n << 1));
    if (__n == 0) goto LAB_0013a648;
  }
  else {
    __dest = operator_new((__n | 0xf) + 1);
    local_78 = (__n | 0xf) + 2;
    local_70 = __n;
    local_68 = __dest;
  }
  memmove(__dest,__s,__n);
LAB_0013a648:
  *(undefined1 *)((long)__dest + __n) = 0;
                    /* try { // try from 0013a64c to 0013a657 has its CatchHandler @ 0013a6d4 */
  ph::Pulsar6DofRuntime::loadLibraries
            ((Pulsar6DofRuntime *)(lVar1 + 0x1a8),(basic_string *)&local_78);
  if ((local_78 & 1) != 0) {
    operator_delete(local_68);
  }
  if (pcVar2 != (char *)0x0) {
    (**(code **)(*param_1 + 0x550))(param_1,param_3,pcVar2);
  }
  lVar1 = ph::gEngine + 0x1b1;
  if ((*(byte *)(ph::gEngine + 0x1b0) & 1) != 0) {
    lVar1 = *(long *)(ph::gEngine + 0x1c0);
  }
  (**(code **)(*param_1 + 0x538))(param_1,lVar1);
  return;
}



// Java_dev_pulsar_home_VrEngineNative_drainInteractionTraces @ 0x00145c60

undefined8 Java_dev_pulsar_home_VrEngineNative_drainInteractionTraces(long *param_1)

{
  undefined8 uVar1;
  undefined8 uVar2;
  basic_string *pbVar3;
  long lVar4;
  ulong uVar5;
  byte *pbVar6;
  basic_string *pbVar7;
  basic_string *pbVar8;
  long lVar9;
  long lVar10;
  undefined8 uVar11;
  basic_string *local_78;
  basic_string *local_70;
  basic_string *local_68;
  
  uVar1 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  lVar9 = ph::gEngine;
  if (ph::gEngine == 0) {
                    /* WARNING: Could not recover jumptable at 0x00145edc. Too many branches */
                    /* WARNING: Treating indirect jump as call */
    uVar1 = (**(code **)(*param_1 + 0x560))(param_1,0,uVar1,0);
    return uVar1;
  }
  local_78 = (basic_string *)0x0;
  local_70 = (basic_string *)0x0;
  local_68 = (basic_string *)0x0;
                    /* try { // try from 00145cb4 to 00145cbb has its CatchHandler @ 00145f50 */
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  if (*(ulong *)(ph::gEngine + 0x3e88) != 0) {
                    /* try { // try from 00145cc8 to 00145ccf has its CatchHandler @ 00145f48 */
    std::__ndk1::
    vector<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>,std::__ndk1::allocator<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>>>
    ::reserve((vector<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>,std::__ndk1::allocator<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>>>
               *)&local_78,*(ulong *)(ph::gEngine + 0x3e88));
    lVar4 = *(long *)(ph::gEngine + 0x3e88);
    lVar10 = ph::gEngine;
    while (ph::gEngine = lVar10, lVar4 != 0) {
      pbVar3 = (basic_string *)
               (*(long *)(*(long *)(lVar10 + 0x3e68) + (*(ulong *)(lVar10 + 16000) / 0xaa) * 8) +
               (*(ulong *)(lVar10 + 16000) % 0xaa) * 0x18);
      if (local_70 < local_68) {
        uVar11 = *(undefined8 *)(pbVar3 + 8);
        uVar2 = *(undefined8 *)pbVar3;
        pbVar7 = local_70 + 0x18;
        *(undefined8 *)(local_70 + 0x10) = *(undefined8 *)(pbVar3 + 0x10);
        *(undefined8 *)(local_70 + 8) = uVar11;
        *(undefined8 *)local_70 = uVar2;
        *(undefined8 *)(pbVar3 + 8) = 0;
        *(undefined8 *)(pbVar3 + 0x10) = 0;
        *(undefined8 *)pbVar3 = 0;
      }
      else {
                    /* try { // try from 00145d48 to 00145d4f has its CatchHandler @ 00145f54 */
        pbVar7 = std::__ndk1::
                 vector<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>,std::__ndk1::allocator<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>>>
                 ::
                 __push_back_slow_path<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>>
                           ((vector<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>,std::__ndk1::allocator<std::__ndk1::basic_string<char,std::__ndk1::char_traits<char>,std::__ndk1::allocator<char>>>>
                             *)&local_78,pbVar3);
        lVar10 = ph::gEngine;
      }
      uVar5 = *(ulong *)(lVar10 + 16000);
      pbVar6 = (byte *)(*(long *)(*(long *)(lVar10 + 0x3e68) + (uVar5 / 0xaa) * 8) +
                       (uVar5 % 0xaa) * 0x18);
      local_70 = pbVar7;
      if ((*pbVar6 & 1) != 0) {
        operator_delete(*(void **)(pbVar6 + 0x10));
        uVar5 = *(ulong *)(lVar10 + 16000);
      }
      *(ulong *)(lVar10 + 16000) = uVar5 + 1;
      *(long *)(lVar10 + 0x3e88) = *(long *)(lVar10 + 0x3e88) + -1;
      if (0x153 < uVar5 + 1) {
        operator_delete((void *)**(undefined8 **)(lVar10 + 0x3e68));
        *(long *)(lVar10 + 0x3e68) = *(long *)(lVar10 + 0x3e68) + 8;
        *(long *)(lVar10 + 16000) = *(long *)(lVar10 + 16000) + -0xaa;
      }
      lVar10 = ph::gEngine;
      lVar4 = *(long *)(ph::gEngine + 0x3e88);
    }
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar9 + 0x2f10));
                    /* try { // try from 00145df8 to 00145e07 has its CatchHandler @ 00145f4c */
  uVar1 = (**(code **)(*param_1 + 0x560))
                    (param_1,(int)((ulong)((long)local_70 - (long)local_78) >> 3) * -0x55555555,
                     uVar1,0);
  pbVar3 = local_70;
  if (local_70 != local_78) {
    lVar9 = 0;
    uVar5 = 0;
    do {
      pbVar3 = local_78 + lVar9;
      pbVar7 = *(basic_string **)(pbVar3 + 0x10);
      if (((byte)*pbVar3 & 1) == 0) {
        pbVar7 = pbVar3 + 1;
      }
                    /* try { // try from 00145e44 to 00145e7f has its CatchHandler @ 00145f64 */
      uVar2 = (**(code **)(*param_1 + 0x538))(param_1,pbVar7);
      (**(code **)(*param_1 + 0x570))(param_1,uVar1,uVar5 & 0xffffffff,uVar2);
      (**(code **)(*param_1 + 0xb8))(param_1,uVar2);
      uVar5 = uVar5 + 1;
      lVar9 = lVar9 + 0x18;
      pbVar3 = local_78;
    } while (uVar5 < (ulong)(((long)local_70 - (long)local_78 >> 3) * -0x5555555555555555));
  }
  if (pbVar3 != (basic_string *)0x0) {
    pbVar7 = local_70;
    if (local_70 != pbVar3) {
      do {
        pbVar8 = pbVar7 + -0x18;
        if (((byte)*pbVar8 & 1) != 0) {
          operator_delete(*(void **)(pbVar7 + -8));
        }
        pbVar7 = pbVar8;
      } while (pbVar8 != pbVar3);
      pbVar7 = local_78;
    }
    local_70 = pbVar3;
    operator_delete(pbVar7);
  }
  return uVar1;
}



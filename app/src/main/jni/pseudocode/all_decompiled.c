// ============================================================
// PULSAR Home — libpulsar_home.so 反编译伪代码 (Ghidra 12.2)
// 源文件: lib/arm64-v8a/libpulsar_home.so (ARM aarch64)
// 说明: 编译器 clang 18 + LTO + bolt 优化, 伪代码供理解逻辑, 非原始源码
// ============================================================


/* ===== Java_dev_pulsar_home_VrEngineNative_configureWindow  @ 0x00144df4 ===== */

void Java_dev_pulsar_home_VrEngineNative_configureWindow
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               uint param_9,char param_10,undefined4 param_11,char param_12,char param_13)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_9 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine + (ulong)param_9 * 0x78;
    *(undefined4 *)(lVar2 + 0x2f48) = param_1;
    *(bool *)(lVar2 + 0x2f38) = param_10 == '\x01';
    *(undefined4 *)(lVar2 + 0x2f4c) = param_2;
    *(undefined4 *)(lVar2 + 0x2f50) = param_3;
    *(undefined4 *)(lVar2 + 0x2f54) = param_4;
    *(undefined4 *)(lVar2 + 0x2f58) = param_5;
    *(undefined4 *)(lVar2 + 0x2f5c) = param_6;
    *(undefined4 *)(lVar2 + 0x2f88) = param_11;
    *(bool *)(lVar2 + 0x2f8c) = param_12 == '\x01';
    *(bool *)(lVar2 + 0x2f60) = param_13 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
    return;
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_consumeRenderStats  @ 0x00146330 ===== */

undefined8 Java_dev_pulsar_home_VrEngineNative_consumeRenderStats(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  int local_60 [12];
  
  lVar1 = ph::gEngine;
  local_60[8] = 0;
  local_60[9] = 0;
  local_60[2] = 0;
  local_60[3] = 0;
  local_60[0] = 0;
  local_60[1] = 0;
  local_60[6] = 0;
  local_60[7] = 0;
  local_60[4] = 0;
  local_60[5] = 0;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
                    /* try { // try from 00146374 to 0014637f has its CatchHandler @ 001463d8 */
    ph::RenderTimingStats::consume((RenderTimingStats *)(ph::gEngine + 0x33c8),local_60);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x598))(param_1,10);
  (**(code **)(*param_1 + 0x698))(param_1,uVar2,0,10,local_60);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_create  @ 0x00144c00 ===== */

VrEngine * Java_dev_pulsar_home_VrEngineNative_create(void)

{
  VrEngine *this;
  
  this = ph::gEngine;
  if (ph::gEngine == (VrEngine *)0x0) {
    this = operator_new(0x3ec8);
                    /* try { // try from 00144c20 to 00144c27 has its CatchHandler @ 00144c3c */
    ph::VrEngine::VrEngine(this);
  }
  ph::gEngine = this;
  return this;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_drainInteractionTraces  @ 0x00145c60 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_endExternalSession  @ 0x00145884 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_feedCv10Hid  @ 0x00146510 ===== */

uint Java_dev_pulsar_home_VrEngineNative_feedCv10Hid
               (long *param_1,undefined8 param_2,long param_3,int param_4)

{
  uint uVar1;
  uchar local_230 [512];
  
  uVar1 = 0;
  if ((0x3b < param_4) && (param_3 != 0)) {
    if (ph::gEngine != 0) {
      if (0x1ff < param_4) {
        param_4 = 0x200;
      }
      local_230[8] = '\0';
      local_230[9] = '\0';
      local_230[10] = '\0';
      local_230[0xb] = '\0';
      local_230[0xc] = '\0';
      local_230[0xd] = '\0';
      local_230[0xe] = '\0';
      local_230[0xf] = '\0';
      local_230[0] = '\0';
      local_230[1] = '\0';
      local_230[2] = '\0';
      local_230[3] = '\0';
      local_230[4] = '\0';
      local_230[5] = '\0';
      local_230[6] = '\0';
      local_230[7] = '\0';
      local_230[0x18] = '\0';
      local_230[0x19] = '\0';
      local_230[0x1a] = '\0';
      local_230[0x1b] = '\0';
      local_230[0x1c] = '\0';
      local_230[0x1d] = '\0';
      local_230[0x1e] = '\0';
      local_230[0x1f] = '\0';
      local_230[0x10] = '\0';
      local_230[0x11] = '\0';
      local_230[0x12] = '\0';
      local_230[0x13] = '\0';
      local_230[0x14] = '\0';
      local_230[0x15] = '\0';
      local_230[0x16] = '\0';
      local_230[0x17] = '\0';
      local_230[0x28] = '\0';
      local_230[0x29] = '\0';
      local_230[0x2a] = '\0';
      local_230[0x2b] = '\0';
      local_230[0x2c] = '\0';
      local_230[0x2d] = '\0';
      local_230[0x2e] = '\0';
      local_230[0x2f] = '\0';
      local_230[0x20] = '\0';
      local_230[0x21] = '\0';
      local_230[0x22] = '\0';
      local_230[0x23] = '\0';
      local_230[0x24] = '\0';
      local_230[0x25] = '\0';
      local_230[0x26] = '\0';
      local_230[0x27] = '\0';
      local_230[0x38] = '\0';
      local_230[0x39] = '\0';
      local_230[0x3a] = '\0';
      local_230[0x3b] = '\0';
      local_230[0x3c] = '\0';
      local_230[0x3d] = '\0';
      local_230[0x3e] = '\0';
      local_230[0x3f] = '\0';
      local_230[0x30] = '\0';
      local_230[0x31] = '\0';
      local_230[0x32] = '\0';
      local_230[0x33] = '\0';
      local_230[0x34] = '\0';
      local_230[0x35] = '\0';
      local_230[0x36] = '\0';
      local_230[0x37] = '\0';
      local_230[0x48] = '\0';
      local_230[0x49] = '\0';
      local_230[0x4a] = '\0';
      local_230[0x4b] = '\0';
      local_230[0x4c] = '\0';
      local_230[0x4d] = '\0';
      local_230[0x4e] = '\0';
      local_230[0x4f] = '\0';
      local_230[0x40] = '\0';
      local_230[0x41] = '\0';
      local_230[0x42] = '\0';
      local_230[0x43] = '\0';
      local_230[0x44] = '\0';
      local_230[0x45] = '\0';
      local_230[0x46] = '\0';
      local_230[0x47] = '\0';
      local_230[0x58] = '\0';
      local_230[0x59] = '\0';
      local_230[0x5a] = '\0';
      local_230[0x5b] = '\0';
      local_230[0x5c] = '\0';
      local_230[0x5d] = '\0';
      local_230[0x5e] = '\0';
      local_230[0x5f] = '\0';
      local_230[0x50] = '\0';
      local_230[0x51] = '\0';
      local_230[0x52] = '\0';
      local_230[0x53] = '\0';
      local_230[0x54] = '\0';
      local_230[0x55] = '\0';
      local_230[0x56] = '\0';
      local_230[0x57] = '\0';
      local_230[0x68] = '\0';
      local_230[0x69] = '\0';
      local_230[0x6a] = '\0';
      local_230[0x6b] = '\0';
      local_230[0x6c] = '\0';
      local_230[0x6d] = '\0';
      local_230[0x6e] = '\0';
      local_230[0x6f] = '\0';
      local_230[0x60] = '\0';
      local_230[0x61] = '\0';
      local_230[0x62] = '\0';
      local_230[99] = '\0';
      local_230[100] = '\0';
      local_230[0x65] = '\0';
      local_230[0x66] = '\0';
      local_230[0x67] = '\0';
      local_230[0x78] = '\0';
      local_230[0x79] = '\0';
      local_230[0x7a] = '\0';
      local_230[0x7b] = '\0';
      local_230[0x7c] = '\0';
      local_230[0x7d] = '\0';
      local_230[0x7e] = '\0';
      local_230[0x7f] = '\0';
      local_230[0x70] = '\0';
      local_230[0x71] = '\0';
      local_230[0x72] = '\0';
      local_230[0x73] = '\0';
      local_230[0x74] = '\0';
      local_230[0x75] = '\0';
      local_230[0x76] = '\0';
      local_230[0x77] = '\0';
      local_230[0x88] = '\0';
      local_230[0x89] = '\0';
      local_230[0x8a] = '\0';
      local_230[0x8b] = '\0';
      local_230[0x8c] = '\0';
      local_230[0x8d] = '\0';
      local_230[0x8e] = '\0';
      local_230[0x8f] = '\0';
      local_230[0x80] = '\0';
      local_230[0x81] = '\0';
      local_230[0x82] = '\0';
      local_230[0x83] = '\0';
      local_230[0x84] = '\0';
      local_230[0x85] = '\0';
      local_230[0x86] = '\0';
      local_230[0x87] = '\0';
      local_230[0x98] = '\0';
      local_230[0x99] = '\0';
      local_230[0x9a] = '\0';
      local_230[0x9b] = '\0';
      local_230[0x9c] = '\0';
      local_230[0x9d] = '\0';
      local_230[0x9e] = '\0';
      local_230[0x9f] = '\0';
      local_230[0x90] = '\0';
      local_230[0x91] = '\0';
      local_230[0x92] = '\0';
      local_230[0x93] = '\0';
      local_230[0x94] = '\0';
      local_230[0x95] = '\0';
      local_230[0x96] = '\0';
      local_230[0x97] = '\0';
      local_230[0xa8] = '\0';
      local_230[0xa9] = '\0';
      local_230[0xaa] = '\0';
      local_230[0xab] = '\0';
      local_230[0xac] = '\0';
      local_230[0xad] = '\0';
      local_230[0xae] = '\0';
      local_230[0xaf] = '\0';
      local_230[0xa0] = '\0';
      local_230[0xa1] = '\0';
      local_230[0xa2] = '\0';
      local_230[0xa3] = '\0';
      local_230[0xa4] = '\0';
      local_230[0xa5] = '\0';
      local_230[0xa6] = '\0';
      local_230[0xa7] = '\0';
      local_230[0xb8] = '\0';
      local_230[0xb9] = '\0';
      local_230[0xba] = '\0';
      local_230[0xbb] = '\0';
      local_230[0xbc] = '\0';
      local_230[0xbd] = '\0';
      local_230[0xbe] = '\0';
      local_230[0xbf] = '\0';
      local_230[0xb0] = '\0';
      local_230[0xb1] = '\0';
      local_230[0xb2] = '\0';
      local_230[0xb3] = '\0';
      local_230[0xb4] = '\0';
      local_230[0xb5] = '\0';
      local_230[0xb6] = '\0';
      local_230[0xb7] = '\0';
      local_230[200] = '\0';
      local_230[0xc9] = '\0';
      local_230[0xca] = '\0';
      local_230[0xcb] = '\0';
      local_230[0xcc] = '\0';
      local_230[0xcd] = '\0';
      local_230[0xce] = '\0';
      local_230[0xcf] = '\0';
      local_230[0xc0] = '\0';
      local_230[0xc1] = '\0';
      local_230[0xc2] = '\0';
      local_230[0xc3] = '\0';
      local_230[0xc4] = '\0';
      local_230[0xc5] = '\0';
      local_230[0xc6] = '\0';
      local_230[199] = '\0';
      local_230[0xd8] = '\0';
      local_230[0xd9] = '\0';
      local_230[0xda] = '\0';
      local_230[0xdb] = '\0';
      local_230[0xdc] = '\0';
      local_230[0xdd] = '\0';
      local_230[0xde] = '\0';
      local_230[0xdf] = '\0';
      local_230[0xd0] = '\0';
      local_230[0xd1] = '\0';
      local_230[0xd2] = '\0';
      local_230[0xd3] = '\0';
      local_230[0xd4] = '\0';
      local_230[0xd5] = '\0';
      local_230[0xd6] = '\0';
      local_230[0xd7] = '\0';
      local_230[0xe8] = '\0';
      local_230[0xe9] = '\0';
      local_230[0xea] = '\0';
      local_230[0xeb] = '\0';
      local_230[0xec] = '\0';
      local_230[0xed] = '\0';
      local_230[0xee] = '\0';
      local_230[0xef] = '\0';
      local_230[0xe0] = '\0';
      local_230[0xe1] = '\0';
      local_230[0xe2] = '\0';
      local_230[0xe3] = '\0';
      local_230[0xe4] = '\0';
      local_230[0xe5] = '\0';
      local_230[0xe6] = '\0';
      local_230[0xe7] = '\0';
      local_230[0xf8] = '\0';
      local_230[0xf9] = '\0';
      local_230[0xfa] = '\0';
      local_230[0xfb] = '\0';
      local_230[0xfc] = '\0';
      local_230[0xfd] = '\0';
      local_230[0xfe] = '\0';
      local_230[0xff] = '\0';
      local_230[0xf0] = '\0';
      local_230[0xf1] = '\0';
      local_230[0xf2] = '\0';
      local_230[0xf3] = '\0';
      local_230[0xf4] = '\0';
      local_230[0xf5] = '\0';
      local_230[0xf6] = '\0';
      local_230[0xf7] = '\0';
      local_230[0x108] = '\0';
      local_230[0x109] = '\0';
      local_230[0x10a] = '\0';
      local_230[0x10b] = '\0';
      local_230[0x10c] = '\0';
      local_230[0x10d] = '\0';
      local_230[0x10e] = '\0';
      local_230[0x10f] = '\0';
      local_230[0x100] = '\0';
      local_230[0x101] = '\0';
      local_230[0x102] = '\0';
      local_230[0x103] = '\0';
      local_230[0x104] = '\0';
      local_230[0x105] = '\0';
      local_230[0x106] = '\0';
      local_230[0x107] = '\0';
      local_230[0x118] = '\0';
      local_230[0x119] = '\0';
      local_230[0x11a] = '\0';
      local_230[0x11b] = '\0';
      local_230[0x11c] = '\0';
      local_230[0x11d] = '\0';
      local_230[0x11e] = '\0';
      local_230[0x11f] = '\0';
      local_230[0x110] = '\0';
      local_230[0x111] = '\0';
      local_230[0x112] = '\0';
      local_230[0x113] = '\0';
      local_230[0x114] = '\0';
      local_230[0x115] = '\0';
      local_230[0x116] = '\0';
      local_230[0x117] = '\0';
      local_230[0x128] = '\0';
      local_230[0x129] = '\0';
      local_230[0x12a] = '\0';
      local_230[299] = '\0';
      local_230[300] = '\0';
      local_230[0x12d] = '\0';
      local_230[0x12e] = '\0';
      local_230[0x12f] = '\0';
      local_230[0x120] = '\0';
      local_230[0x121] = '\0';
      local_230[0x122] = '\0';
      local_230[0x123] = '\0';
      local_230[0x124] = '\0';
      local_230[0x125] = '\0';
      local_230[0x126] = '\0';
      local_230[0x127] = '\0';
      local_230[0x138] = '\0';
      local_230[0x139] = '\0';
      local_230[0x13a] = '\0';
      local_230[0x13b] = '\0';
      local_230[0x13c] = '\0';
      local_230[0x13d] = '\0';
      local_230[0x13e] = '\0';
      local_230[0x13f] = '\0';
      local_230[0x130] = '\0';
      local_230[0x131] = '\0';
      local_230[0x132] = '\0';
      local_230[0x133] = '\0';
      local_230[0x134] = '\0';
      local_230[0x135] = '\0';
      local_230[0x136] = '\0';
      local_230[0x137] = '\0';
      local_230[0x148] = '\0';
      local_230[0x149] = '\0';
      local_230[0x14a] = '\0';
      local_230[0x14b] = '\0';
      local_230[0x14c] = '\0';
      local_230[0x14d] = '\0';
      local_230[0x14e] = '\0';
      local_230[0x14f] = '\0';
      local_230[0x140] = '\0';
      local_230[0x141] = '\0';
      local_230[0x142] = '\0';
      local_230[0x143] = '\0';
      local_230[0x144] = '\0';
      local_230[0x145] = '\0';
      local_230[0x146] = '\0';
      local_230[0x147] = '\0';
      local_230[0x158] = '\0';
      local_230[0x159] = '\0';
      local_230[0x15a] = '\0';
      local_230[0x15b] = '\0';
      local_230[0x15c] = '\0';
      local_230[0x15d] = '\0';
      local_230[0x15e] = '\0';
      local_230[0x15f] = '\0';
      local_230[0x150] = '\0';
      local_230[0x151] = '\0';
      local_230[0x152] = '\0';
      local_230[0x153] = '\0';
      local_230[0x154] = '\0';
      local_230[0x155] = '\0';
      local_230[0x156] = '\0';
      local_230[0x157] = '\0';
      local_230[0x168] = '\0';
      local_230[0x169] = '\0';
      local_230[0x16a] = '\0';
      local_230[0x16b] = '\0';
      local_230[0x16c] = '\0';
      local_230[0x16d] = '\0';
      local_230[0x16e] = '\0';
      local_230[0x16f] = '\0';
      local_230[0x160] = '\0';
      local_230[0x161] = '\0';
      local_230[0x162] = '\0';
      local_230[0x163] = '\0';
      local_230[0x164] = '\0';
      local_230[0x165] = '\0';
      local_230[0x166] = '\0';
      local_230[0x167] = '\0';
      local_230[0x178] = '\0';
      local_230[0x179] = '\0';
      local_230[0x17a] = '\0';
      local_230[0x17b] = '\0';
      local_230[0x17c] = '\0';
      local_230[0x17d] = '\0';
      local_230[0x17e] = '\0';
      local_230[0x17f] = '\0';
      local_230[0x170] = '\0';
      local_230[0x171] = '\0';
      local_230[0x172] = '\0';
      local_230[0x173] = '\0';
      local_230[0x174] = '\0';
      local_230[0x175] = '\0';
      local_230[0x176] = '\0';
      local_230[0x177] = '\0';
      local_230[0x188] = '\0';
      local_230[0x189] = '\0';
      local_230[0x18a] = '\0';
      local_230[0x18b] = '\0';
      local_230[0x18c] = '\0';
      local_230[0x18d] = '\0';
      local_230[0x18e] = '\0';
      local_230[399] = '\0';
      local_230[0x180] = '\0';
      local_230[0x181] = '\0';
      local_230[0x182] = '\0';
      local_230[0x183] = '\0';
      local_230[0x184] = '\0';
      local_230[0x185] = '\0';
      local_230[0x186] = '\0';
      local_230[0x187] = '\0';
      local_230[0x198] = '\0';
      local_230[0x199] = '\0';
      local_230[0x19a] = '\0';
      local_230[0x19b] = '\0';
      local_230[0x19c] = '\0';
      local_230[0x19d] = '\0';
      local_230[0x19e] = '\0';
      local_230[0x19f] = '\0';
      local_230[400] = '\0';
      local_230[0x191] = '\0';
      local_230[0x192] = '\0';
      local_230[0x193] = '\0';
      local_230[0x194] = '\0';
      local_230[0x195] = '\0';
      local_230[0x196] = '\0';
      local_230[0x197] = '\0';
      local_230[0x1a8] = '\0';
      local_230[0x1a9] = '\0';
      local_230[0x1aa] = '\0';
      local_230[0x1ab] = '\0';
      local_230[0x1ac] = '\0';
      local_230[0x1ad] = '\0';
      local_230[0x1ae] = '\0';
      local_230[0x1af] = '\0';
      local_230[0x1a0] = '\0';
      local_230[0x1a1] = '\0';
      local_230[0x1a2] = '\0';
      local_230[0x1a3] = '\0';
      local_230[0x1a4] = '\0';
      local_230[0x1a5] = '\0';
      local_230[0x1a6] = '\0';
      local_230[0x1a7] = '\0';
      local_230[0x1b8] = '\0';
      local_230[0x1b9] = '\0';
      local_230[0x1ba] = '\0';
      local_230[0x1bb] = '\0';
      local_230[0x1bc] = '\0';
      local_230[0x1bd] = '\0';
      local_230[0x1be] = '\0';
      local_230[0x1bf] = '\0';
      local_230[0x1b0] = '\0';
      local_230[0x1b1] = '\0';
      local_230[0x1b2] = '\0';
      local_230[0x1b3] = '\0';
      local_230[0x1b4] = '\0';
      local_230[0x1b5] = '\0';
      local_230[0x1b6] = '\0';
      local_230[0x1b7] = '\0';
      local_230[0x1c8] = '\0';
      local_230[0x1c9] = '\0';
      local_230[0x1ca] = '\0';
      local_230[0x1cb] = '\0';
      local_230[0x1cc] = '\0';
      local_230[0x1cd] = '\0';
      local_230[0x1ce] = '\0';
      local_230[0x1cf] = '\0';
      local_230[0x1c0] = '\0';
      local_230[0x1c1] = '\0';
      local_230[0x1c2] = '\0';
      local_230[0x1c3] = '\0';
      local_230[0x1c4] = '\0';
      local_230[0x1c5] = '\0';
      local_230[0x1c6] = '\0';
      local_230[0x1c7] = '\0';
      local_230[0x1d8] = '\0';
      local_230[0x1d9] = '\0';
      local_230[0x1da] = '\0';
      local_230[0x1db] = '\0';
      local_230[0x1dc] = '\0';
      local_230[0x1dd] = '\0';
      local_230[0x1de] = '\0';
      local_230[0x1df] = '\0';
      local_230[0x1d0] = '\0';
      local_230[0x1d1] = '\0';
      local_230[0x1d2] = '\0';
      local_230[0x1d3] = '\0';
      local_230[0x1d4] = '\0';
      local_230[0x1d5] = '\0';
      local_230[0x1d6] = '\0';
      local_230[0x1d7] = '\0';
      local_230[0x1e8] = '\0';
      local_230[0x1e9] = '\0';
      local_230[0x1ea] = '\0';
      local_230[0x1eb] = '\0';
      local_230[0x1ec] = '\0';
      local_230[0x1ed] = '\0';
      local_230[0x1ee] = '\0';
      local_230[0x1ef] = '\0';
      local_230[0x1e0] = '\0';
      local_230[0x1e1] = '\0';
      local_230[0x1e2] = '\0';
      local_230[0x1e3] = '\0';
      local_230[0x1e4] = '\0';
      local_230[0x1e5] = '\0';
      local_230[0x1e6] = '\0';
      local_230[0x1e7] = '\0';
      local_230[0x1f8] = '\0';
      local_230[0x1f9] = '\0';
      local_230[0x1fa] = '\0';
      local_230[0x1fb] = '\0';
      local_230[0x1fc] = '\0';
      local_230[0x1fd] = '\0';
      local_230[0x1fe] = '\0';
      local_230[0x1ff] = '\0';
      local_230[0x1f0] = '\0';
      local_230[0x1f1] = '\0';
      local_230[0x1f2] = '\0';
      local_230[499] = '\0';
      local_230[500] = '\0';
      local_230[0x1f5] = '\0';
      local_230[0x1f6] = '\0';
      local_230[0x1f7] = '\0';
      (**(code **)(*param_1 + 0x640))(param_1,param_3,0,param_4,local_230);
      uVar1 = ph::ImuFusion::feedCv10Hid60((ImuFusion *)(ph::gEngine + 0x580),local_230,param_4);
      uVar1 = uVar1 & 1;
    }
  }
  return uVar1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof  @ 0x001461d8 ===== */

void Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               uint param_10,char param_11)

{
  long lVar1;
  long lVar2;
  __time_t _Var3;
  long lVar4;
  long lVar5;
  float fVar6;
  undefined8 uVar7;
  undefined8 uVar8;
  timespec local_70;
  
  if ((param_10 < 2) && (ph::gEngine != 0)) {
    local_70.tv_sec = 0;
    local_70.tv_nsec = 0;
    clock_gettime(1,&local_70);
    lVar5 = local_70.tv_nsec;
    _Var3 = local_70.tv_sec;
    lVar1 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine;
    lVar4 = 0;
    *(bool *)(ph::gEngine + (ulong)param_10 * 0x30 + 0x3368) = param_11 == '\x01';
    if (param_11 == '\x01') {
      lVar4 = lVar5 + _Var3 * 1000000000;
      fVar6 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
      if (1e-07 <= fVar6) {
        fVar6 = 1.0 / fVar6;
        uVar7 = CONCAT44(param_2 * fVar6,param_1 * fVar6);
        uVar8 = CONCAT44(param_4 * fVar6,param_3 * fVar6);
      }
      else {
        uVar8 = 0x3f80000000000000;
        uVar7 = 0;
      }
      lVar5 = lVar2 + (ulong)param_10 * 0x30;
      *(undefined8 *)(lVar5 + 0x3380) = uVar8;
      *(undefined8 *)(lVar5 + 0x3378) = uVar7;
      *(undefined4 *)(lVar5 + 0x3388) = param_5;
      *(undefined4 *)(lVar5 + 0x338c) = param_6;
      *(undefined4 *)(lVar5 + 0x3390) = param_7;
    }
    *(long *)(lVar2 + (ulong)param_10 * 0x30 + 0x3370) = lVar4;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof  @ 0x0014604c ===== */

void Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               undefined8 param_10)

{
  char cVar1;
  long lVar2;
  long lVar3;
  __time_t _Var4;
  long lVar5;
  float fVar6;
  timespec local_90;
  
  if (ph::gEngine != 0) {
    local_90.tv_sec = 0;
    local_90.tv_nsec = 0;
    clock_gettime(1,&local_90);
    lVar5 = local_90.tv_nsec;
    _Var4 = local_90.tv_sec;
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar3 = ph::gEngine;
    fVar6 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
    if (1e-07 <= fVar6) {
      fVar6 = 1.0 / fVar6;
      param_1 = fVar6 * param_1;
      param_2 = fVar6 * param_2;
      param_3 = fVar6 * param_3;
      fVar6 = fVar6 * param_4;
    }
    else {
      param_1 = 0.0;
      param_2 = 0.0;
      param_3 = 0.0;
      fVar6 = 1.0;
    }
    cVar1 = *(char *)(ph::gEngine + 0x3310);
    *(float *)(ph::gEngine + 0x3330) = param_1;
    *(float *)(lVar3 + 0x3334) = param_2;
    *(float *)(lVar3 + 0x3338) = param_3;
    *(float *)(lVar3 + 0x333c) = fVar6;
    if (cVar1 == '\0') {
      *(undefined1 *)(lVar3 + 0x3310) = 1;
      *(float *)(lVar3 + 0x3358) = fVar6;
      *(undefined4 *)(lVar3 + 0x335c) = param_5;
      *(float *)(lVar3 + 0x334c) = -param_1;
      *(float *)(lVar3 + 0x3350) = -param_2;
      *(float *)(lVar3 + 0x3354) = -param_3;
      *(undefined4 *)(lVar3 + 0x3360) = param_6;
      *(undefined4 *)(lVar3 + 0x3364) = param_7;
      *(int *)(lVar3 + 0x332c) = *(int *)(lVar3 + 0x332c) + 1;
    }
    *(undefined4 *)(lVar3 + 0x3340) = param_5;
    *(undefined4 *)(lVar3 + 0x3344) = param_6;
    *(undefined4 *)(lVar3 + 0x3348) = param_7;
    *(undefined8 *)(lVar3 + 0x3320) = param_10;
    *(long *)(lVar3 + 0x3318) = lVar5 + _Var4 * 1000000000;
    *(int *)(lVar3 + 0x3328) = *(int *)(lVar3 + 0x3328) + 1;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedImu  @ 0x001464c8 ===== */

void Java_dev_pulsar_home_VrEngineNative_feedImu
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               long param_9)

{
  undefined4 local_28;
  undefined4 uStack_24;
  undefined4 local_20;
  undefined4 local_1c;
  undefined4 uStack_18;
  undefined4 local_14;
  
  if (ph::gEngine != 0) {
    local_28 = param_4;
    uStack_24 = param_5;
    local_20 = param_6;
    local_1c = param_1;
    uStack_18 = param_2;
    local_14 = param_3;
    ph::ImuFusion::update
              ((ImuFusion *)(ph::gEngine + 0x580),param_9,(Vec3 *)&local_1c,(Vec3 *)&local_28);
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getControllerModelStatus  @ 0x001471bc ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_getHoveredHit  @ 0x00146960 ===== */

undefined8 Java_dev_pulsar_home_VrEngineNative_getHoveredHit(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  float local_40;
  undefined4 uStack_3c;
  undefined4 local_38;
  
  lVar1 = ph::gEngine;
  local_38 = 0x3f000000;
  local_40 = -1.0;
  uStack_3c = 0x3f000000;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    local_40 = (float)*(int *)(ph::gEngine + 0x3bf4);
    uStack_3c = (undefined4)*(undefined8 *)(ph::gEngine + 0x3bf8);
    local_38 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x3bf8) >> 0x20);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,3);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,3,&local_40);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getImuDebug  @ 0x001465dc ===== */

undefined8 Java_dev_pulsar_home_VrEngineNative_getImuDebug(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  undefined8 local_70;
  float fStack_68;
  undefined4 uStack_64;
  undefined4 local_60;
  undefined4 uStack_5c;
  undefined4 uStack_58;
  undefined4 uStack_54;
  undefined4 uStack_50;
  undefined4 local_4c;
  undefined8 local_48;
  float local_40;
  
  lVar1 = ph::gEngine;
  local_40 = 0.0;
  uStack_58 = 0;
  uStack_54 = 0;
  local_60 = 0;
  uStack_5c = 0;
  local_48 = 0;
  uStack_50 = 0;
  local_4c = 0;
  fStack_68 = 0.0;
  uStack_64 = 0;
  local_70 = 0;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    local_70 = NEON_scvtf(*(undefined8 *)(ph::gEngine + 0x638),4);
    fStack_68 = (float)*(int *)(ph::gEngine + 0x640);
    local_4c = *(undefined4 *)(ph::gEngine + 0x65c);
    uStack_5c = (undefined4)*(undefined8 *)(ph::gEngine + 0x64c);
    uStack_58 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x64c) >> 0x20);
    uStack_64 = (undefined4)*(undefined8 *)(ph::gEngine + 0x644);
    local_60 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x644) >> 0x20);
    uStack_54 = (undefined4)*(undefined8 *)(ph::gEngine + 0x654);
    uStack_50 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x654) >> 0x20);
    local_48 = CONCAT44((float)((ulong)*(undefined8 *)(ph::gEngine + 0x5d4) >> 0x20) / 0.017453292,
                        (float)*(undefined8 *)(ph::gEngine + 0x5d4) / 0.017453292);
    local_40 = *(float *)(ph::gEngine + 0x5dc) / 0.017453292;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x580));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,0xd);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,0xd,&local_70);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getTrackingState  @ 0x00146474 ===== */

undefined4 Java_dev_pulsar_home_VrEngineNative_getTrackingState(void)

{
  long lVar1;
  undefined4 uVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    uVar2 = 0;
  }
  else {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    uVar2 = *(undefined4 *)(ph::gEngine + 0x3bf0);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getWindowHoveredHit  @ 0x00146a18 ===== */

undefined8
Java_dev_pulsar_home_VrEngineNative_getWindowHoveredHit
          (long *param_1,undefined8 param_2,uint param_3)

{
  long lVar1;
  undefined8 uVar2;
  long lVar3;
  undefined4 uVar4;
  undefined8 local_50;
  undefined4 local_48;
  
  lVar1 = ph::gEngine;
  local_48 = 0x3f000000;
  local_50 = 0x3f00000000000000;
  if ((param_3 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar3 = ph::gEngine + (ulong)param_3 * 0x78;
    uVar4 = 0;
    if (*(char *)(lVar3 + 0x2fa0) != '\0') {
      uVar4 = 0x3f800000;
    }
    local_50 = CONCAT44(*(undefined4 *)(lVar3 + 0x2fa8),uVar4);
    local_48 = *(undefined4 *)(lVar3 + 0x2fac);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,3);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,3,&local_50);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getWindowTexture  @ 0x00144ccc ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_handleControllerButton  @ 0x001459c4 ===== */

undefined8
Java_dev_pulsar_home_VrEngineNative_handleControllerButton
          (long *param_1,undefined8 param_2,bool param_3)

{
  undefined8 uVar1;
  int local_88;
  int local_80;
  undefined8 local_7c;
  int local_74;
  undefined8 local_70;
  int local_68;
  undefined8 local_64;
  long local_58;
  undefined8 local_50;
  undefined8 uStack_48;
  float local_40;
  undefined4 local_3c;
  undefined4 uStack_38;
  float local_34;
  undefined4 uStack_30;
  undefined4 uStack_2c;
  float fStack_28;
  
  uStack_48 = 0x3f0000003f000000;
  local_50 = 0xbf800000bf800000;
  uStack_38 = 0x3f000000;
  local_40 = -1.0;
  local_3c = 0x3f000000;
  uStack_2c = 0x3f000000;
  fStack_28 = 0.0;
  local_34 = -1.0;
  uStack_30 = 0x3f000000;
  if (ph::gEngine != 0) {
    ph::VrEngine::handleControllerButton((int)ph::gEngine,param_3);
    uStack_48 = local_7c;
    local_40 = (float)local_74;
    local_34 = (float)local_68;
    local_3c = (undefined4)local_70;
    uStack_38 = (undefined4)((ulong)local_70 >> 0x20);
    local_50 = CONCAT44((float)local_80,(float)local_88);
    fStack_28 = (float)local_58;
    uStack_30 = (undefined4)local_64;
    uStack_2c = (undefined4)((ulong)local_64 >> 0x20);
  }
  uVar1 = (**(code **)(*param_1 + 0x5a8))(param_1,0xb);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar1,0,0xb,&local_50);
  return uVar1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_initSurface  @ 0x00144c50 ===== */

uint Java_dev_pulsar_home_VrEngineNative_initSurface
               (undefined8 param_1,undefined8 param_2,long param_3,int param_4,int param_5)

{
  uint uVar1;
  ANativeWindow *pAVar2;
  
  uVar1 = 0;
  if ((param_3 != 0) && (ph::gEngine != (VrEngine *)0x0)) {
    pAVar2 = (ANativeWindow *)ANativeWindow_fromSurface(param_1,param_3);
    uVar1 = 0;
    if (pAVar2 != (ANativeWindow *)0x0) {
      uVar1 = ph::VrEngine::initEgl(ph::gEngine,pAVar2,param_4,param_5);
      uVar1 = uVar1 & 1;
    }
  }
  return uVar1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_load6DofRuntime  @ 0x00147520 ===== */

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
                    /* WARNING: Could not recover jumptable at 0x001475e8. Too many branches */
                    /* WARNING: Treating indirect jump as call */
    (**(code **)(*param_1 + 0x538))(param_1,&UNK_00121236);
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
    if (__n == 0) goto LAB_00147618;
  }
  else {
    __dest = operator_new((__n | 0xf) + 1);
    local_78 = (__n | 0xf) + 2;
    local_70 = __n;
    local_68 = __dest;
  }
  memmove(__dest,__s,__n);
LAB_00147618:
  *(undefined1 *)((long)__dest + __n) = 0;
                    /* try { // try from 0014761c to 00147627 has its CatchHandler @ 001476a4 */
  ph::Pulsar6DofRuntime::loadLibraries
            ((Pulsar6DofRuntime *)(lVar1 + 0x668),(basic_string *)&local_78);
  if ((local_78 & 1) != 0) {
    operator_delete(local_68);
  }
  if (pcVar2 != (char *)0x0) {
    (**(code **)(*param_1 + 0x550))(param_1,param_3,pcVar2);
  }
  lVar1 = ph::gEngine + 0x671;
  if ((*(byte *)(ph::gEngine + 0x670) & 1) != 0) {
    lVar1 = *(long *)(ph::gEngine + 0x680);
  }
  (**(code **)(*param_1 + 0x538))(param_1,lVar1);
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_loadControllerMesh  @ 0x00146b00 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_loadControllerTexture  @ 0x00146df4 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity  @ 0x00145830 ===== */

void Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity(void)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  *(undefined4 *)(ph::gEngine + 0x32fc) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_push6DofImu  @ 0x00147798 ===== */

void Java_dev_pulsar_home_VrEngineNative_push6DofImu
               (undefined8 param_1,undefined4 param_2,undefined4 param_3,uint param_4,
               undefined4 param_5,undefined4 param_6,uint param_7,undefined8 param_8,
               undefined8 param_9,undefined8 param_10)

{
  long lVar1;
  long lVar2;
  char acStack_1c0 [248];
  undefined8 local_c8;
  undefined8 uStack_c0;
  undefined8 local_b8;
  undefined8 *puStack_b0;
  undefined8 local_a8;
  undefined8 local_a0;
  undefined8 uStack_98;
  undefined4 local_90;
  undefined4 uStack_8c;
  ulong local_88;
  
  lVar1 = ph::gEngine;
  if (((ph::gEngine != 0) && (*(char *)(ph::gEngine + 0x669) != '\0')) &&
     (lVar2 = *(long *)(ph::gEngine + 0x6a8), lVar2 != 0)) {
    *(undefined8 *)(ph::gEngine + 0x2ef8) = param_10;
    local_a8 = 0;
    local_a0 = 0;
    _local_90 = CONCAT44(param_3,param_2);
    local_88 = (ulong)param_4;
    puStack_b0 = (undefined8 *)0x0;
    local_b8 = 0;
    uStack_c0 = 0;
    local_c8 = 0;
    uStack_98 = param_1;
    strncpy(acStack_1c0,"fmt:imu",0xff);
    uStack_c0 = 0x20;
    local_b8 = param_10;
    puStack_b0 = &local_a0;
    (**(code **)(*(long *)(lVar1 + 0x698) + 0x70))(lVar2,acStack_1c0);
    local_a8 = 0;
    local_a0 = 1;
    _local_90 = CONCAT44(param_6,param_5);
    local_88 = (ulong)param_7;
    puStack_b0 = (undefined8 *)0x0;
    local_b8 = 0;
    uStack_c0 = 0;
    local_c8 = 0;
    uStack_98 = param_1;
    strncpy(acStack_1c0,"fmt:imu",0xff);
    uStack_c0 = 0x20;
    local_b8 = param_10;
    puStack_b0 = &local_a0;
    (**(code **)(*(long *)(lVar1 + 0x698) + 0x70))(*(undefined8 *)(lVar1 + 0x6a8),acStack_1c0);
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_push6DofStereo  @ 0x001478d8 ===== */

uint Java_dev_pulsar_home_VrEngineNative_push6DofStereo
               (long *param_1,undefined8 param_2,ulong param_3,uint param_4,long param_5,
               long param_6)

{
  uint uVar1;
  uchar *puVar2;
  uchar *puVar3;
  uint uVar4;
  
  if (param_6 == 0) {
    return 0;
  }
  if (param_5 == 0) {
    return 0;
  }
  if (ph::gEngine == 0) {
    return 0;
  }
  puVar2 = (uchar *)(**(code **)(*param_1 + 0x5c0))(param_1,param_5,0);
  puVar3 = (uchar *)(**(code **)(*param_1 + 0x5c0))(param_1,param_6,0);
  if ((puVar2 == (uchar *)0x0) || (puVar3 == (uchar *)0x0)) {
    uVar4 = 0;
    uVar1 = 0;
    if (puVar2 == (uchar *)0x0) goto LAB_001479ac;
  }
  else {
    uVar1 = ph::Pulsar6DofRuntime::pushStereoAFrame
                      ((Pulsar6DofRuntime *)(ph::gEngine + 0x668),param_3,param_4,puVar2,puVar3);
  }
  uVar4 = uVar1;
  (**(code **)(*param_1 + 0x600))(param_1,param_5,puVar2,2);
LAB_001479ac:
  if (puVar3 != (uchar *)0x0) {
    (**(code **)(*param_1 + 0x600))(param_1,param_6,puVar3,2);
  }
  return uVar4 & 1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_recenter  @ 0x001466d0 ===== */

void Java_dev_pulsar_home_VrEngineNative_recenter(void)

{
  undefined8 *puVar1;
  long lVar2;
  long lVar3;
  float fVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float local_38;
  float fStack_34;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
  fVar5 = *(float *)(lVar2 + 0x5b0);
  fVar6 = *(float *)(lVar2 + 0x5ac);
  fVar8 = *(float *)(lVar2 + 0x5a8);
  fVar9 = fVar8 + fVar5 * 0.0;
  fVar7 = fVar5 * -0.0 - fVar6;
  fVar4 = fVar6 * -0.0 + fVar8 * 0.0;
  fVar9 = fVar9 + fVar9;
  fVar7 = fVar7 + fVar7;
  fVar4 = fVar4 + fVar4;
  fVar4 = atan2f(-(-(fVar5 * fVar9) + fVar4 * fVar6 + *(float *)(lVar2 + 0x5b4) * fVar7 + 0.0),
                 -(*(float *)(lVar2 + 0x5b4) * fVar4 + -1.0 + -(fVar6 * fVar7) + fVar9 * fVar8));
  sincosf(fVar4 * -0.5,&fStack_34,&local_38);
  *(undefined1 *)(lVar2 + 0x608) = 0;
  *(float *)(lVar2 + 0x5bc) = fStack_34;
  *(float *)(lVar2 + 0x5c4) = local_38;
  *(float *)(lVar2 + 0x5b8) = fStack_34 * 0.0;
  *(float *)(lVar2 + 0x5c0) = fStack_34 * 0.0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x580));
  lVar2 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2e94));
  *(undefined1 *)(lVar2 + 0x2ef4) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2e94));
  lVar2 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar3 = ph::gEngine;
  puVar1 = (undefined8 *)(ph::gEngine + 0x3ea4);
  *(undefined8 *)(ph::gEngine + 0x3c48) = 0;
  *puVar1 = 0;
  *(undefined8 *)(lVar3 + 0x3eac) = 0;
  *(undefined8 *)(lVar3 + 0x3c00) = 0xffffffffffffffff;
  *(undefined8 *)(lVar3 + 0x3eb4) = 0;
  *(undefined8 *)(lVar3 + 0x3ebc) = 0x3f80000000000000;
  *(undefined2 *)(lVar3 + 0x3c08) = 0;
  *(undefined2 *)(lVar3 + 0x3c38) = 0;
  *(undefined8 *)(lVar3 + 0x3c40) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c58) = 0x3f0000003f000000;
  *(undefined1 *)(lVar3 + 0x3c3a) = 0;
  *(undefined8 *)(lVar3 + 0x3c74) = 0;
  *(undefined8 *)(lVar3 + 0x3c6c) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c8c) = 0;
  *(undefined8 *)(lVar3 + 0x3c84) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c7c) = 0xffffffff00000000;
  *(undefined4 *)(lVar3 + 0x3c4f) = 0;
  *(undefined2 *)(lVar3 + 0x3d00) = 0;
  *(undefined8 *)(lVar3 + 0x3e94) = 0;
  *(undefined1 *)(lVar3 + 0x3d18) = 0;
  *(undefined1 *)(lVar3 + 0x3c0a) = 0;
  *(undefined4 *)(lVar3 + 0x3c0c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c3c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c54) = 0xffffffff;
  *(undefined8 *)(lVar3 + 0x3c60) = 0;
  *(undefined4 *)(lVar3 + 0x3c68) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c94) = 0;
  *(undefined4 *)(lVar3 + 0x2f6c) = 0;
  *(undefined8 *)(lVar3 + 0x2f70) = 0;
  *(undefined2 *)(lVar3 + 0x2fa1) = 0;
  *(undefined4 *)(lVar3 + 0x2fa4) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x2fe4) = 0;
  *(undefined8 *)(lVar3 + 0x2fe8) = 0;
  *(undefined2 *)(lVar3 + 0x3019) = 0;
  *(undefined4 *)(lVar3 + 0x301c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x305c) = 0;
  *(undefined8 *)(lVar3 + 0x3060) = 0;
  *(undefined2 *)(lVar3 + 0x3091) = 0;
  *(undefined4 *)(lVar3 + 0x3094) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x30d4) = 0;
  *(undefined8 *)(lVar3 + 0x30d8) = 0;
  *(undefined2 *)(lVar3 + 0x3109) = 0;
  *(undefined4 *)(lVar3 + 0x310c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x314c) = 0;
  *(undefined8 *)(lVar3 + 0x3150) = 0;
  *(undefined2 *)(lVar3 + 0x3181) = 0;
  *(undefined4 *)(lVar3 + 0x3184) = 0xffffffff;
  if (*(char *)(lVar3 + 0x3310) != '\0') {
    *(undefined8 *)(lVar3 + 0x335c) = *(undefined8 *)(lVar3 + 0x3340);
    *(undefined4 *)(lVar3 + 0x3364) = *(undefined4 *)(lVar3 + 0x3348);
    *(undefined4 *)(lVar3 + 0x3358) = *(undefined4 *)(lVar3 + 0x333c);
    *(ulong *)(lVar3 + 0x334c) =
         CONCAT44(-(float)((ulong)*(undefined8 *)(lVar3 + 0x3330) >> 0x20),
                  -(float)*(undefined8 *)(lVar3 + 0x3330));
    *(float *)(lVar3 + 0x3354) = -*(float *)(lVar3 + 0x3338);
    *(int *)(lVar3 + 0x332c) = *(int *)(lVar3 + 0x332c) + 1;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_releaseSurface  @ 0x00144cb8 ===== */

void Java_dev_pulsar_home_VrEngineNative_releaseSurface(void)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::releaseEgl(ph::gEngine);
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_renderFrame  @ 0x0014694c ===== */

void Java_dev_pulsar_home_VrEngineNative_renderFrame(float param_1)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::renderFrame(ph::gEngine,param_1);
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_resetImuToForward  @ 0x001453b0 ===== */

void Java_dev_pulsar_home_VrEngineNative_resetImuToForward(void)

{
  undefined8 *puVar1;
  long lVar2;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  puVar1 = (undefined8 *)(ph::gEngine + 0x5a8);
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
  *(undefined4 *)(lVar2 + 0x5fc) = 0;
  *(undefined1 *)(lVar2 + 0x608) = 0;
  *(undefined8 *)(lVar2 + 0x5c8) = 0;
  *(undefined8 *)(lVar2 + 0x5b0) = 0x3f80000000000000;
  *puVar1 = 0;
  *(undefined8 *)(lVar2 + 0x5c0) = 0x3f80000000000000;
  *(undefined8 *)(lVar2 + 0x5b8) = 0;
  *(undefined4 *)(lVar2 + 0x5d0) = 0;
  *(undefined8 *)(lVar2 + 0x600) = 0x3f80000000000000;
  *(undefined4 *)(lVar2 + 0x5f8) = 0;
  *(undefined8 *)(lVar2 + 0x5f0) = 0;
  *(undefined4 *)(lVar2 + 0x5ec) = 0;
  *(undefined1 *)(lVar2 + 0x628) = 0;
  *(undefined8 *)(lVar2 + 0x618) = 0;
  *(undefined8 *)(lVar2 + 0x610) = 0;
  *(undefined4 *)(lVar2 + 0x620) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x580));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_resetWindowScales  @ 0x001457c8 ===== */

void Java_dev_pulsar_home_VrEngineNative_resetWindowScales(void)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x2f78) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x2ff0) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x3068) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x30e0) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x3158) = 0x3f800000;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig  @ 0x00145218 ===== */

void Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig
               (float param_1,undefined1 param_2 [16],undefined4 param_3,undefined4 param_4,
               undefined8 param_5,undefined8 param_6,uint param_7,char param_8)

{
  VrEngine *pVVar1;
  undefined8 *puVar2;
  VrEngine *pVVar3;
  VrEngine *pVVar4;
  uint uVar5;
  float fVar6;
  float fVar7;
  undefined8 local_e0;
  undefined8 uStack_d8;
  timespec local_d0 [7];
  undefined4 local_60;
  undefined4 uStack_5c;
  undefined4 uStack_58;
  undefined4 uStack_54;
  
  pVVar1 = ph::gEngine;
  if (ph::gEngine != (VrEngine *)0x0) {
    uVar5 = param_7;
    if (1 < (int)param_7) {
      uVar5 = 2;
    }
    uVar5 = uVar5 & ((int)uVar5 >> 0x1f ^ 0xffffffffU);
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    uStack_5c = 0x3a83126f;
    fVar6 = 0.0;
    if (0.0 <= param_1) {
      fVar6 = param_1;
    }
    fVar7 = 35.0;
    if (fVar6 <= 35.0) {
      fVar7 = fVar6;
    }
    *(float *)(pVVar1 + 0x634) = fVar7 * 0.001;
    std::__ndk1::mutex::unlock((mutex *)(pVVar1 + 0x580));
    pVVar1 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    pVVar1[0x60a] = (VrEngine)(param_8 == '\x01' || param_7 == 1);
    std::__ndk1::mutex::unlock((mutex *)(pVVar1 + 0x580));
    local_60 = ph::ImuFusion::sampleForRender(0.0);
    local_d0[0].tv_sec = 0;
    local_d0[0].tv_nsec = 0;
    uStack_58 = param_3;
    uStack_54 = param_4;
    clock_gettime(1,local_d0);
    pVVar3 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    pVVar4 = ph::gEngine;
    pVVar1 = ph::gEngine + 0x3e9c;
    ph::gEngine[0x3ea0] = (VrEngine)(param_8 == '\x01');
    if (*(uint *)pVVar1 != uVar5) {
                    /* try { // try from 00145334 to 00145343 has its CatchHandler @ 0014539c */
      ph::ExternalPoseState::sample((long)(pVVar4 + 0x3310));
      puVar2 = (undefined8 *)&local_60;
      if ((char)local_d0[0].tv_sec != '\0') {
        puVar2 = (undefined8 *)((ulong)local_d0 | 4);
      }
      uStack_d8 = puVar2[1];
      local_e0 = *puVar2;
                    /* try { // try from 00145364 to 0014536f has its CatchHandler @ 00145398 */
      ph::VrEngine::switchCinemaLockModeLocked(ph::gEngine,uVar5,(Quat *)&local_e0);
    }
    std::__ndk1::mutex::unlock((mutex *)(pVVar3 + 0x2f10));
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setControllerGrab  @ 0x00145f78 ===== */

bool Java_dev_pulsar_home_VrEngineNative_setControllerGrab
               (undefined8 param_1,undefined8 param_2,bool param_3,char param_4)

{
  bool bVar1;
  int local_58;
  
  bVar1 = ph::gEngine != 0;
  if (bVar1) {
    ph::VrEngine::handleControllerButton((int)ph::gEngine,param_3);
  }
  return bVar1 && (local_58 != 0 && param_4 != '\x01');
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setControllerModelPreview  @ 0x00146fb4 ===== */

void Java_dev_pulsar_home_VrEngineNative_setControllerModelPreview
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x4c0) = param_3 == '\x01';
  *(undefined1 *)(lVar2 + 0x4c1) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setControllerModelTransform  @ 0x0014701c ===== */

void Java_dev_pulsar_home_VrEngineNative_setControllerModelTransform
               (float param_1,float param_2,float param_3,float param_4,float param_5,
               undefined4 param_6,undefined4 param_7,undefined4 param_8,undefined8 param_9,
               undefined8 param_10,uint param_11,char param_12)

{
  long lVar1;
  long lVar2;
  undefined8 uVar3;
  undefined8 uVar4;
  float fVar5;
  undefined8 uVar6;
  undefined8 uVar7;
  float in_stack_00000000;
  float in_stack_00000008;
  float in_stack_00000010;
  float in_stack_00000018;
  
  lVar2 = ph::gEngine;
  if ((1 < param_11) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar1 = ph::gEngine + (ulong)param_11 * 0x40;
  *(bool *)(lVar1 + 0x440) = 0.0 < param_1 && param_12 == '\x01';
  *(float *)(lVar1 + 0x444) = param_1;
  fVar5 = SQRT(param_3 * param_3 + param_2 * param_2 + param_4 * param_4 + param_5 * param_5);
  uVar4 = 0x3f80000000000000;
  uVar3 = 0;
  uVar6 = uVar3;
  uVar7 = uVar4;
  if (1e-07 <= fVar5) {
    fVar5 = 1.0 / fVar5;
    uVar6 = CONCAT44(param_3 * fVar5,param_2 * fVar5);
    uVar7 = CONCAT44(param_5 * fVar5,param_4 * fVar5);
  }
  *(undefined4 *)(lVar1 + 0x458) = param_6;
  *(undefined8 *)(lVar1 + 0x450) = uVar7;
  *(undefined8 *)(lVar1 + 0x448) = uVar6;
  *(undefined4 *)(lVar1 + 0x45c) = param_7;
  *(undefined4 *)(lVar1 + 0x460) = param_8;
  fVar5 = SQRT(in_stack_00000008 * in_stack_00000008 + in_stack_00000000 * in_stack_00000000 +
               in_stack_00000010 * in_stack_00000010 + in_stack_00000018 * in_stack_00000018);
  if (1e-07 <= fVar5) {
    fVar5 = 1.0 / fVar5;
    uVar3 = CONCAT44(in_stack_00000008 * fVar5,in_stack_00000000 * fVar5);
    uVar4 = CONCAT44(in_stack_00000018 * fVar5,in_stack_00000010 * fVar5);
  }
  *(undefined8 *)(lVar1 + 0x46c) = uVar4;
  *(undefined8 *)(lVar1 + 0x464) = uVar3;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setControllerStick  @ 0x00145fd0 ===== */

void Java_dev_pulsar_home_VrEngineNative_setControllerStick
               (undefined4 param_1,undefined4 param_2,undefined8 param_3,undefined8 param_4,
               uint param_5)

{
  long lVar1;
  long lVar2;
  
  lVar2 = ph::gEngine;
  if ((param_5 < 2) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar1 = ph::gEngine + (ulong)param_5 * 4;
    *(undefined4 *)(lVar1 + 0x3cc0) = param_1;
    *(undefined4 *)(lVar1 + 0x3cc8) = param_2;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
    return;
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setHudButtonRects  @ 0x00145558 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_setInteractionTraceEnabled  @ 0x00145ab4 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_setOptics  @ 0x001450c4 ===== */

void Java_dev_pulsar_home_VrEngineNative_setOptics
               (float param_1,undefined4 param_2,undefined4 param_3,undefined8 param_4,
               undefined8 param_5,char param_6,char param_7)

{
  long lVar1;
  long lVar2;
  float fVar3;
  float fVar4;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x574) = param_3;
  fVar3 = 55.0;
  if (55.0 <= param_1) {
    fVar3 = param_1;
  }
  fVar4 = 80.0;
  if (fVar3 <= 80.0) {
    fVar4 = fVar3;
  }
  *(bool *)(lVar2 + 0x57c) = param_6 == '\x01';
  *(bool *)(lVar2 + 0x57d) = param_7 == '\x01';
  *(float *)(lVar2 + 0x568) = fVar4 * 0.001;
  *(float *)(lVar2 + 0x570) = (fVar4 + -64.0) * 0.0045;
  *(undefined4 *)(lVar2 + 0x32d0) = param_2;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setPointerAngles  @ 0x00145434 ===== */

void Java_dev_pulsar_home_VrEngineNative_setPointerAngles(undefined4 param_1,undefined4 param_2)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x32d8) = param_1;
  *(undefined4 *)(lVar2 + 0x32dc) = param_2;
  *(undefined8 *)(lVar2 + 0x32fc) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setPointerOptions  @ 0x001454a8 ===== */

void Java_dev_pulsar_home_VrEngineNative_setPointerOptions
               (undefined4 param_1,undefined8 param_2,undefined8 param_3,char param_4,char param_5,
               char param_6)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x32e2) = param_4 == '\x01';
  *(bool *)(lVar2 + 0x32e3) = param_5 == '\x01';
  *(bool *)(lVar2 + 0x32e4) = param_6 == '\x01';
  *(undefined4 *)(lVar2 + 0x32e8) = param_1;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setSharpness  @ 0x00145048 ===== */

void Java_dev_pulsar_home_VrEngineNative_setSharpness(float param_1)

{
  long lVar1;
  float fVar2;
  float fVar3;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  fVar2 = 0.0;
  if (0.0 <= param_1) {
    fVar2 = param_1;
  }
  fVar3 = 1.0;
  if (fVar2 <= 1.0) {
    fVar3 = fVar2;
  }
  *(float *)(ph::gEngine + 0x578) = fVar3;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setStabilization  @ 0x001451c8 ===== */

void Java_dev_pulsar_home_VrEngineNative_setStabilization
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
  *(bool *)(lVar1 + 0x609) = param_3 == '\x01';
  *(undefined1 *)(lVar1 + 0x608) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x580));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setTrackingOptions  @ 0x001463ec ===== */

void Java_dev_pulsar_home_VrEngineNative_setTrackingOptions
               (undefined8 param_1,undefined8 param_2,char param_3,char param_4)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x32e1) = param_3 == '\x01';
  *(bool *)(lVar2 + 0x32e0) = param_4 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix  @ 0x00144cf4 ===== */

void Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix
               (long *param_1,undefined8 param_2,uint param_3,long param_4,char param_5)

{
  long lVar1;
  int iVar2;
  
  lVar1 = ph::gEngine;
  if ((4 < param_3) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
                    /* try { // try from 00144d48 to 00144d8b has its CatchHandler @ 00144de0 */
  if ((param_4 != 0) && (iVar2 = (**(code **)(*param_1 + 0x558))(param_1,param_4), 0xf < iVar2)) {
    (**(code **)(*param_1 + 0x668))
              (param_1,param_4,0,0x10,ph::gEngine + (ulong)param_3 * 0x40 + 0x3190);
  }
  *(bool *)(ph::gEngine + (ulong)param_3 * 0x78 + 0x2f39) = param_5 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setWindowTexSize  @ 0x00144fac ===== */

void Java_dev_pulsar_home_VrEngineNative_setWindowTexSize
               (undefined8 param_1,undefined8 param_2,uint param_3,int param_4,int param_5)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((4 < param_3) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  if (0 < param_4) {
    *(int *)(ph::gEngine + (ulong)param_3 * 0x78 + 0x2f40) = param_4;
  }
  if (0 < param_5) {
    *(int *)(lVar2 + (ulong)param_3 * 0x78 + 0x2f44) = param_5;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop  @ 0x00144f10 ===== */

void Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined8 param_5,undefined8 param_6,uint param_7)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_7 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine + (ulong)param_7 * 0x78;
    *(undefined4 *)(lVar2 + 0x2f90) = param_1;
    *(undefined4 *)(lVar2 + 0x2f94) = param_2;
    *(undefined4 *)(lVar2 + 0x2f98) = param_3;
    *(undefined4 *)(lVar2 + 0x2f9c) = param_4;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
    return;
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_start6DofSlam  @ 0x001476c0 ===== */

uint Java_dev_pulsar_home_VrEngineNative_start6DofSlam
               (long *param_1,undefined8 param_2,long param_3)

{
  int iVar1;
  uint uVar2;
  uchar *__s;
  
  uVar2 = 0;
  if ((param_3 != 0) && (ph::gEngine != 0)) {
    iVar1 = (**(code **)(*param_1 + 0x558))(param_1,param_3);
    if (iVar1 == 0x27e0) {
      __s = operator_new(0x27e0);
      memset(__s,0,0x27e0);
                    /* try { // try from 00147734 to 0014775b has its CatchHandler @ 00147784 */
      (**(code **)(*param_1 + 0x640))(param_1,param_3,0,0x27e0,__s);
      uVar2 = ph::Pulsar6DofRuntime::startSlam
                        ((Pulsar6DofRuntime *)(ph::gEngine + 0x668),__s,0x27e0);
      uVar2 = uVar2 & 1;
      operator_delete(__s);
    }
    else {
      uVar2 = 0;
    }
  }
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_stop6Dof  @ 0x001479e8 ===== */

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



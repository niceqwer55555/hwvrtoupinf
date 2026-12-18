// ============================================================
// PULSAR Home — libpulsar_home.so 反编译伪代码 (Ghidra 12.2)
// 源文件: lib/arm64-v8a/libpulsar_home.so (ARM aarch64)
// 说明: 编译器 clang 18 + LTO + bolt 优化, 伪代码供理解逻辑, 非原始源码
// ============================================================


/* ===== Java_dev_pulsar_home_VrEngineNative_configureWindow  @ 0x001396c4 ===== */

void Java_dev_pulsar_home_VrEngineNative_configureWindow
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               uint param_9,char param_10,undefined4 param_11,char param_12,char param_13)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_9 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    lVar2 = ph::gEngine + (ulong)param_9 * 0x5c;
    *(undefined4 *)(lVar2 + 0x2a80) = param_1;
    *(bool *)(lVar2 + 0x2a78) = param_10 == '\x01';
    *(undefined4 *)(lVar2 + 0x2a84) = param_2;
    *(undefined4 *)(lVar2 + 0x2a88) = param_3;
    *(undefined4 *)(lVar2 + 0x2a8c) = param_4;
    *(undefined4 *)(lVar2 + 0x2a90) = param_5;
    *(undefined4 *)(lVar2 + 0x2a94) = param_6;
    *(undefined4 *)(lVar2 + 0x2ab0) = param_11;
    *(bool *)(lVar2 + 0x2ab4) = param_12 == '\x01';
    *(bool *)(lVar2 + 0x2a98) = param_13 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
    return;
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_create  @ 0x001394d0 ===== */

VrEngine * Java_dev_pulsar_home_VrEngineNative_create(void)

{
  VrEngine *this;
  
  this = ph::gEngine;
  if (ph::gEngine == (VrEngine *)0x0) {
    this = operator_new(0x2e70);
                    /* try { // try from 001394f0 to 001394f7 has its CatchHandler @ 0013950c */
    ph::VrEngine::VrEngine(this);
  }
  ph::gEngine = this;
  return this;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedCv10Hid  @ 0x0013a144 ===== */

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
      uVar1 = ph::ImuFusion::feedCv10Hid60((ImuFusion *)(ph::gEngine + 0xc0),local_230,param_4);
      uVar1 = uVar1 & 1;
    }
  }
  return uVar1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof  @ 0x00139edc ===== */

void Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               uint param_10,char param_11)

{
  long lVar1;
  long lVar2;
  float fVar3;
  undefined8 uVar4;
  undefined8 uVar5;
  
  lVar1 = ph::gEngine;
  if ((1 < param_10) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + (ulong)param_10 * 0x24 + 0x2e00) = param_11 == '\x01';
  if (param_11 == '\x01') {
    fVar3 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
    if (1e-07 <= fVar3) {
      fVar3 = 1.0 / fVar3;
      uVar4 = CONCAT44(param_2 * fVar3,param_1 * fVar3);
      uVar5 = CONCAT44(param_4 * fVar3,param_3 * fVar3);
    }
    else {
      uVar5 = 0x3f80000000000000;
      uVar4 = 0;
    }
    lVar2 = lVar2 + (ulong)param_10 * 0x24;
    *(undefined8 *)(lVar2 + 0x2e10) = uVar5;
    *(undefined8 *)(lVar2 + 0x2e08) = uVar4;
    *(undefined4 *)(lVar2 + 0x2e18) = param_5;
    *(undefined4 *)(lVar2 + 0x2e1c) = param_6;
    *(undefined4 *)(lVar2 + 0x2e20) = param_7;
    *(undefined4 *)(lVar2 + 0x2e04) = 0;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof  @ 0x00139d90 ===== */

void Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7)

{
  char cVar1;
  long lVar2;
  long lVar3;
  float fVar4;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar3 = ph::gEngine;
  fVar4 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
  if (1e-07 <= fVar4) {
    fVar4 = 1.0 / fVar4;
    param_1 = fVar4 * param_1;
    param_2 = fVar4 * param_2;
    param_3 = fVar4 * param_3;
    fVar4 = fVar4 * param_4;
  }
  else {
    param_1 = 0.0;
    param_2 = 0.0;
    param_3 = 0.0;
    fVar4 = 1.0;
  }
  cVar1 = *(char *)(ph::gEngine + 0x2dc0);
  *(float *)(ph::gEngine + 0x2dc8) = param_1;
  *(float *)(lVar3 + 0x2dcc) = param_2;
  *(float *)(lVar3 + 0x2dd0) = param_3;
  *(float *)(lVar3 + 0x2dd4) = fVar4;
  if (cVar1 == '\0') {
    *(float *)(lVar3 + 0x2df0) = fVar4;
    *(undefined4 *)(lVar3 + 0x2df4) = param_5;
    *(undefined4 *)(lVar3 + 0x2df8) = param_6;
    *(undefined4 *)(lVar3 + 0x2dfc) = param_7;
    *(float *)(lVar3 + 0x2de4) = -param_1;
    *(float *)(lVar3 + 0x2de8) = -param_2;
    *(float *)(lVar3 + 0x2dec) = -param_3;
    *(undefined1 *)(lVar3 + 0x2dc0) = 1;
  }
  *(undefined4 *)(lVar3 + 0x2dd8) = param_5;
  *(undefined4 *)(lVar3 + 0x2ddc) = param_6;
  *(undefined4 *)(lVar3 + 0x2de0) = param_7;
  *(undefined4 *)(lVar3 + 0x2dc4) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_feedImu  @ 0x0013a0fc ===== */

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
              ((ImuFusion *)(ph::gEngine + 0xc0),param_9,(Vec3 *)&local_1c,(Vec3 *)&local_28);
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getHoveredHit  @ 0x0013a498 ===== */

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
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    local_40 = (float)*(int *)(ph::gEngine + 0x2e4c);
    uStack_3c = (undefined4)*(undefined8 *)(ph::gEngine + 0x2e50);
    local_38 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x2e50) >> 0x20);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,3);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,3,&local_40);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getImuDebug  @ 0x0013a210 ===== */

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
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
    local_70 = NEON_scvtf(*(undefined8 *)(ph::gEngine + 0x178),4);
    fStack_68 = (float)*(int *)(ph::gEngine + 0x180);
    local_4c = *(undefined4 *)(ph::gEngine + 0x19c);
    uStack_5c = (undefined4)*(undefined8 *)(ph::gEngine + 0x18c);
    uStack_58 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x18c) >> 0x20);
    uStack_64 = (undefined4)*(undefined8 *)(ph::gEngine + 0x184);
    local_60 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x184) >> 0x20);
    uStack_54 = (undefined4)*(undefined8 *)(ph::gEngine + 0x194);
    uStack_50 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x194) >> 0x20);
    local_48 = CONCAT44((float)((ulong)*(undefined8 *)(ph::gEngine + 0x114) >> 0x20) / 0.017453292,
                        (float)*(undefined8 *)(ph::gEngine + 0x114) / 0.017453292);
    local_40 = *(float *)(ph::gEngine + 0x11c) / 0.017453292;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0xc0));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,0xd);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,0xd,&local_70);
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getTrackingState  @ 0x0013a0a8 ===== */

undefined4 Java_dev_pulsar_home_VrEngineNative_getTrackingState(void)

{
  long lVar1;
  undefined4 uVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    uVar2 = 0;
  }
  else {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    uVar2 = *(undefined4 *)(ph::gEngine + 0x2e48);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  }
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_getWindowTexture  @ 0x0013959c ===== */

undefined4
Java_dev_pulsar_home_VrEngineNative_getWindowTexture
          (undefined8 param_1,undefined8 param_2,uint param_3)

{
  undefined4 uVar1;
  
  uVar1 = 0;
  if ((param_3 < 5) && (ph::gEngine != 0)) {
    uVar1 = *(undefined4 *)(ph::gEngine + (ulong)param_3 * 0x5c + 0x2a7c);
  }
  return uVar1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_initSurface  @ 0x00139520 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_load6DofRuntime  @ 0x0013a550 ===== */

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



/* ===== Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity  @ 0x00139d3c ===== */

void Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity(void)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  *(undefined4 *)(ph::gEngine + 0x2db0) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_push6DofImu  @ 0x0013a7c8 ===== */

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
  if (((ph::gEngine != 0) && (*(char *)(ph::gEngine + 0x1a9) != '\0')) &&
     (lVar2 = *(long *)(ph::gEngine + 0x1e8), lVar2 != 0)) {
    *(undefined8 *)(ph::gEngine + 0x2a38) = param_10;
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
    (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x70))(lVar2,acStack_1c0);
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
    (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x70))(*(undefined8 *)(lVar1 + 0x1e8),acStack_1c0);
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_push6DofStereo  @ 0x0013a908 ===== */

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
    if (puVar2 == (uchar *)0x0) goto LAB_0013a9dc;
  }
  else {
    uVar1 = ph::Pulsar6DofRuntime::pushStereoAFrame
                      ((Pulsar6DofRuntime *)(ph::gEngine + 0x1a8),param_3,param_4,puVar2,puVar3);
  }
  uVar4 = uVar1;
  (**(code **)(*param_1 + 0x600))(param_1,param_5,puVar2,2);
LAB_0013a9dc:
  if (puVar3 != (uchar *)0x0) {
    (**(code **)(*param_1 + 0x600))(param_1,param_6,puVar3,2);
  }
  return uVar4 & 1;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_recenter  @ 0x0013a304 ===== */

void Java_dev_pulsar_home_VrEngineNative_recenter(void)

{
  undefined8 *puVar1;
  char *pcVar2;
  long lVar3;
  long lVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float fVar10;
  float local_38;
  float fStack_34;
  
  lVar3 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  fVar7 = *(float *)(lVar3 + 0xec);
  fVar6 = *(float *)(lVar3 + 0xf0);
  fVar9 = *(float *)(lVar3 + 0xe8);
  fVar10 = fVar9 + fVar6 * 0.0;
  fVar8 = fVar6 * -0.0 - fVar7;
  fVar5 = fVar7 * -0.0 + fVar9 * 0.0;
  fVar10 = fVar10 + fVar10;
  fVar8 = fVar8 + fVar8;
  fVar5 = fVar5 + fVar5;
  fVar5 = atan2f(-(-(fVar6 * fVar10) + fVar5 * fVar7 + *(float *)(lVar3 + 0xf4) * fVar8 + 0.0),
                 -(*(float *)(lVar3 + 0xf4) * fVar5 + -1.0 + -(fVar7 * fVar8) + fVar10 * fVar9));
  sincosf(fVar5 * -0.5,&fStack_34,&local_38);
  *(undefined1 *)(lVar3 + 0x148) = 0;
  *(float *)(lVar3 + 0x104) = local_38;
  *(float *)(lVar3 + 0xf8) = fStack_34 * 0.0;
  *(float *)(lVar3 + 0xfc) = fStack_34;
  *(float *)(lVar3 + 0x100) = fStack_34 * 0.0;
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0xc0));
  lVar3 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x29d4));
  *(undefined1 *)(lVar3 + 0x2a34) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0x29d4));
  lVar3 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar4 = ph::gEngine;
  pcVar2 = (char *)(ph::gEngine + 0x2dc0);
  puVar1 = (undefined8 *)(ph::gEngine + 0x2e60);
  *(undefined8 *)(ph::gEngine + 0x2e68) = 0;
  *puVar1 = 0;
  if (*pcVar2 != '\0') {
    *(undefined8 *)(lVar4 + 0x2df4) = *(undefined8 *)(lVar4 + 0x2dd8);
    *(undefined4 *)(lVar4 + 0x2df0) = *(undefined4 *)(lVar4 + 0x2dd4);
    *(ulong *)(lVar4 + 0x2de4) =
         CONCAT44(-(float)((ulong)*(undefined8 *)(lVar4 + 0x2dc8) >> 0x20),
                  -(float)*(undefined8 *)(lVar4 + 0x2dc8));
    *(float *)(lVar4 + 0x2dec) = -*(float *)(lVar4 + 0x2dd0);
    *(undefined4 *)(lVar4 + 0x2dfc) = *(undefined4 *)(lVar4 + 0x2de0);
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_releaseSurface  @ 0x00139588 ===== */

void Java_dev_pulsar_home_VrEngineNative_releaseSurface(void)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::releaseEgl(ph::gEngine);
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_renderFrame  @ 0x0013a484 ===== */

void Java_dev_pulsar_home_VrEngineNative_renderFrame(float param_1)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::renderFrame(ph::gEngine,param_1);
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_resetImuToForward  @ 0x00139ba4 ===== */

void Java_dev_pulsar_home_VrEngineNative_resetImuToForward(void)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  *(undefined8 *)(lVar1 + 0x130) = 0;
  *(undefined8 *)(lVar1 + 0x138) = 0;
  *(undefined1 *)(lVar1 + 0x148) = 0;
  *(undefined8 *)(lVar1 + 0x108) = 0;
  *(undefined8 *)(lVar1 + 0xf0) = 0x3f80000000000000;
  *(undefined8 *)(lVar1 + 0xe8) = 0;
  *(undefined8 *)(lVar1 + 0x100) = 0x3f80000000000000;
  *(undefined8 *)(lVar1 + 0xf8) = 0;
  *(undefined4 *)(lVar1 + 0x110) = 0;
  *(undefined8 *)(lVar1 + 0x140) = 0x3f80000000000000;
  *(undefined4 *)(lVar1 + 300) = 0;
  *(undefined1 *)(lVar1 + 0x168) = 0;
  *(undefined8 *)(lVar1 + 0x150) = 0;
  *(undefined8 *)(lVar1 + 0x158) = 0;
  *(undefined4 *)(lVar1 + 0x160) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0xc0));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig  @ 0x001399cc ===== */

void Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig
               (float param_1,undefined8 param_2,undefined8 param_3,uint param_4,char param_5)

{
  uint uVar1;
  long lVar2;
  long lVar3;
  uint uVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float fVar10;
  float local_48;
  float local_44;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    lVar3 = ph::gEngine;
    uVar4 = param_4;
    if (1 < (int)param_4) {
      uVar4 = 2;
    }
    uVar4 = uVar4 & ((int)uVar4 >> 0x1f ^ 0xffffffffU);
    uVar1 = *(uint *)(ph::gEngine + 0x2e58);
    *(bool *)(ph::gEngine + 0x2e5c) = param_5 == '\x01';
    *(uint *)(lVar3 + 0x2e58) = uVar4;
    if (uVar1 != uVar4) {
      *(undefined8 *)(lVar3 + 0x2e68) = 0;
      *(undefined8 *)(lVar3 + 0x2e60) = 0;
    }
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2a50));
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
    fVar5 = 0.0;
    if (0.0 <= param_1) {
      fVar5 = param_1;
    }
    fVar6 = 35.0;
    if (fVar5 <= 35.0) {
      fVar6 = fVar5;
    }
    *(float *)(lVar2 + 0x174) = fVar6 * 0.001;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
    *(bool *)(lVar2 + 0x14a) = param_4 == 1 || param_5 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
    lVar2 = ph::gEngine;
    if ((param_4 != 2) && (uVar1 == 2)) {
      std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
      fVar7 = *(float *)(lVar2 + 0xec);
      fVar6 = *(float *)(lVar2 + 0xf0);
      fVar9 = *(float *)(lVar2 + 0xe8);
      fVar10 = fVar9 + fVar6 * 0.0;
      fVar8 = fVar6 * -0.0 - fVar7;
      fVar5 = fVar7 * -0.0 + fVar9 * 0.0;
      fVar10 = fVar10 + fVar10;
      fVar8 = fVar8 + fVar8;
      fVar5 = fVar5 + fVar5;
      fVar5 = atan2f(-(-(fVar6 * fVar10) + fVar5 * fVar7 + *(float *)(lVar2 + 0xf4) * fVar8 + 0.0),
                     -(*(float *)(lVar2 + 0xf4) * fVar5 + -1.0 + -(fVar7 * fVar8) + fVar10 * fVar9))
      ;
      sincosf(fVar5 * -0.5,&local_44,&local_48);
      *(float *)(lVar2 + 0x104) = local_48;
      *(float *)(lVar2 + 0xf8) = local_44 * 0.0;
      *(float *)(lVar2 + 0xfc) = local_44;
      *(float *)(lVar2 + 0x100) = local_44 * 0.0;
      *(undefined1 *)(lVar2 + 0x148) = 0;
      std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
      return;
    }
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setOptics  @ 0x0013987c ===== */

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
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  fVar3 = 55.0;
  if (55.0 <= param_1) {
    fVar3 = param_1;
  }
  fVar4 = 80.0;
  if (fVar3 <= 80.0) {
    fVar4 = fVar3;
  }
  *(bool *)(ph::gEngine + 0xbc) = param_6 == '\x01';
  *(bool *)(lVar2 + 0xbd) = param_7 == '\x01';
  *(float *)(lVar2 + 0xac) = fVar4 * 0.001;
  *(float *)(lVar2 + 0xb4) = (fVar4 + -64.0) * 0.0045;
  *(undefined4 *)(lVar2 + 0xb8) = param_3;
  *(undefined4 *)(lVar2 + 0x2d84) = param_2;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setPointerAngles  @ 0x00139c1c ===== */

void Java_dev_pulsar_home_VrEngineNative_setPointerAngles(undefined4 param_1,undefined4 param_2)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x2d8c) = param_1;
  *(undefined4 *)(lVar2 + 0x2d90) = param_2;
  *(undefined4 *)(lVar2 + 0x2db0) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setPointerOptions  @ 0x00139c8c ===== */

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
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x2d96) = param_4 == '\x01';
  *(bool *)(lVar2 + 0x2d97) = param_5 == '\x01';
  *(bool *)(lVar2 + 0x2d98) = param_6 == '\x01';
  *(undefined4 *)(lVar2 + 0x2d9c) = param_1;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setStabilization  @ 0x0013997c ===== */

void Java_dev_pulsar_home_VrEngineNative_setStabilization
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  *(bool *)(lVar1 + 0x149) = param_3 == '\x01';
  *(undefined1 *)(lVar1 + 0x148) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0xc0));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setTrackingOptions  @ 0x0013a020 ===== */

void Java_dev_pulsar_home_VrEngineNative_setTrackingOptions
               (undefined8 param_1,undefined8 param_2,char param_3,char param_4)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x2d95) = param_3 == '\x01';
  *(bool *)(lVar2 + 0x2d94) = param_4 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix  @ 0x001395c4 ===== */

void Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix
               (long *param_1,undefined8 param_2,uint param_3,long param_4,char param_5)

{
  long lVar1;
  int iVar2;
  
  lVar1 = ph::gEngine;
  if ((4 < param_3) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
                    /* try { // try from 00139618 to 0013965b has its CatchHandler @ 001396b0 */
  if ((param_4 != 0) && (iVar2 = (**(code **)(*param_1 + 0x558))(param_1,param_4), 0xf < iVar2)) {
    (**(code **)(*param_1 + 0x668))
              (param_1,param_4,0,0x10,ph::gEngine + (ulong)param_3 * 0x40 + 0x2c44);
  }
  *(bool *)(ph::gEngine + (ulong)param_3 * 0x5c + 0x2a79) = param_5 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop  @ 0x001397e0 ===== */

void Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined8 param_5,undefined8 param_6,uint param_7)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_7 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    lVar2 = ph::gEngine + (ulong)param_7 * 0x5c;
    *(undefined4 *)(lVar2 + 0x2ab8) = param_1;
    *(undefined4 *)(lVar2 + 0x2abc) = param_2;
    *(undefined4 *)(lVar2 + 0x2ac0) = param_3;
    *(undefined4 *)(lVar2 + 0x2ac4) = param_4;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
    return;
  }
  return;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_start6DofSlam  @ 0x0013a6f0 ===== */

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
                    /* try { // try from 0013a764 to 0013a78b has its CatchHandler @ 0013a7b4 */
      (**(code **)(*param_1 + 0x640))(param_1,param_3,0,0x27e0,__s);
      uVar2 = ph::Pulsar6DofRuntime::startSlam
                        ((Pulsar6DofRuntime *)(ph::gEngine + 0x1a8),__s,0x27e0);
      uVar2 = uVar2 & 1;
      operator_delete(__s);
    }
    else {
      uVar2 = 0;
    }
  }
  return uVar2;
}



/* ===== Java_dev_pulsar_home_VrEngineNative_stop6Dof  @ 0x0013aa18 ===== */

void Java_dev_pulsar_home_VrEngineNative_stop6Dof(void)

{
  long lVar1;
  long lVar2;
  long lVar3;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine != 0) {
    lVar2 = *(long *)(ph::gEngine + 0x1e8);
    if ((lVar2 != 0) && (lVar3 = *(long *)(ph::gEngine + 0x1d8), lVar3 != 0)) {
      if (*(char *)(ph::gEngine + 0x1a9) != '\0') {
        (**(code **)(lVar3 + 0x50))();
        (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x58))(*(undefined8 *)(lVar1 + 0x1e8));
        lVar3 = *(long *)(lVar1 + 0x1d8);
        lVar2 = *(long *)(lVar1 + 0x1e8);
      }
      (**(code **)(lVar3 + 0x28))(lVar2);
      (**(code **)(*(long *)(lVar1 + 0x1d8) + 0xa8))();
      *(undefined8 *)(lVar1 + 0x1e8) = 0;
    }
    *(undefined1 *)(lVar1 + 0x1a9) = 0;
    *(undefined1 *)(lVar1 + 0x2a34) = 0;
  }
  return;
}



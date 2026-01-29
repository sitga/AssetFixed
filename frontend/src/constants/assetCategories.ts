export interface AssetCategoryGroup {
  label: string;
  options: string[];
}

export const assetCategoryGroups: AssetCategoryGroup[] = [
  {
    label: "电子设备",
    options: ["电脑", "打印机", "固定电话", "监控摄像头", "门禁设备", "服务器", "扫码枪"]
  },
  {
    label: "办公设备",
    options: ["文档柜", "办公椅子", "办公桌子"]
  }
];

export const assetCategories = assetCategoryGroups.flatMap((group) => group.options);

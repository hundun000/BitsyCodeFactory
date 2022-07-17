package com.mymt.util;


/**
 * ShopUtil 工具类
 * <p>
 * 对应各层的 商店、神秘老人与商人 类型的商店
 *
 * @author ZYY
 * @since 2018-7-14
 */
public class ShopUtil {

    private static String[] choice = new String[4];

    // 商店事件
    public static void shop(int id) {
        switch (id) {
            case 0:     // 第 3 层商店
                choice = new String[]{"▶增加 800 点生命（25 金币）", "▷增加 4 点攻击（25 金币）", "▷增加 4 点防御（25 金币）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(22)));
                break;
            case 1:     // 第 5 层 神秘老人
                choice = new String[]{"▶提升一级（需要 100 点）", "▷增加攻击5（需要 30 点） ", "▷增加防御5（需要 30 点）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(26)));
                break;
            case 2:     // 第 5 层 商人
                choice = new String[]{"▶购买 1 把黄钥匙（$ 10）", "▷购买 1 把蓝钥匙（$ 50）", "▷购买 1 把红钥匙（$ 100）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(27)));
                break;
            case 3:     // 第 11 层 商店
                choice = new String[]{"▶增加 4000 点生命（100 金币）", "▷增加 20 点攻击（100 金币）", "▷增加 20 点防御（100 金币）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(22)));
                break;
            case 4:     // 第 12 层 商人
                choice = new String[]{"▶卖出 1 把黄钥匙（$ 7）", "▷卖出 1 把黄钥匙（$ 35）", "▷卖出 1 把黄钥匙（$ 70）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(27)));
                break;
            case 5:     // 第 13 层 神秘老人
                choice = new String[]{"▶提升三级（需要 270 点）", "▷增加攻击 17（需要 95 点）", "▷增加防御 17（需要 95 点）", "▷离开商店"};
                //imgIco.setIcon(new ImageIcon(MTGame.imgSource.get(26)));
                break;
        }
    }
}

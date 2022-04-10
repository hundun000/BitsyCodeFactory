package hundun.tool.factory.bitsy.tower;
/**
 * @author hundun
 * Created on 2022/04/20
 */
public enum TowerItem {
    YELLOW_DOOR,
    RED_DOOR
    
    
    
    /*
     * switch (id) {
                case 0:     // 玩家移动
                case 1:     // 砖墙
                case 2:     // 黄门
                case 3:     // 蓝门
                case 4:     // 红门
                case 5:     // 石块
                case 6:     // [道具] 黄钥匙
                case 7:     // [道具] 蓝钥匙
                case 8:     // [道具] 红钥匙
                case 9:     // [道具] 蓝宝石
                case 10:    // [道具] 红宝石
                case 11:    // [道具] 红药水
                case 12:    // [道具] 蓝药水
                case 13:    // 上楼
                case 14:    // 下楼
                case 15:    // 不可通过的护栏
                case 19:    // 火海
                case 20:    // 星空
                case 22:    // 商店
                case 24:    // [对话] 仙子
                case 25:    // [对话] 小偷
                case 26:    // [对话] 老人
                case 27:    // [对话] 商人
                case 28:    // [对话] 公主
                case 30:    // [道具] 小飞羽
                case 31:    // [道具] 大飞羽
                case 32:    // [宝物] 幸运十字架
                case 33:    // [宝物] 圣水瓶
                case 34:    // [宝物] 圣光徽
                case 35:    // [宝物] 风之罗盘
                case 36:    // [道具] 钥匙盒
                case 38:    // [宝物] 星光神榔
                case 39:    // [道具] 金块
                case 40:    // [怪物 monster]
                case 41:    // [怪物 monster]
                case 42:    // [怪物 monster]
                case 43:    // [怪物 monster]
                case 44:    // [怪物 monster]
                case 45:    // [怪物 monster]
                case 46:    // [怪物 monster]
                case 47:    // [怪物 monster]
                case 48:    // [怪物 monster]
                case 49:    // [怪物 monster]
                case 50:    // [怪物 monster]
                case 51:    // [怪物 monster]
                case 52:    // [怪物 monster]
                case 53:    // [怪物 monster]
                case 54:    // [怪物 monster]
                case 55:    // [怪物 monster]
                case 56:    // [怪物 monster]
                case 57:    // [怪物 monster]
                case 58:    // [怪物 monster]
                case 59:    // [怪物 monster]
                case 60:    // [怪物 monster]
                case 61:    // [怪物 monster]
                case 62:    // [怪物 monster]
                case 63:    // [怪物 monster]
                case 64:    // [怪物 monster]
                case 65:    // [怪物 monster]
                case 66:    // [怪物 monster]
                case 67:    // [怪物 monster]
                case 68:    // [怪物 monster]
                case 69:    // [怪物 monster]
                case 70:    // [怪物 monster]
                case 71:    // [宝物] 铁剑
                case 73:    // [宝物] 钢剑
                case 75:    // [宝物] 圣光剑
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    MTGame.playerBean_1.setAttack(MTGame.playerBean_1.getAttack() + 120);
                    MsgUtil.displayMessage("得到 圣光剑 攻击加 120 ！");
                    break;
                case 76:    // [宝物]
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    MTGame.playerBean_1.setDefend(MTGame.playerBean_1.getDefend() + 10);
                    MsgUtil.displayMessage("得到 铁盾 防御加 10 ！");
                    break;
                case 78:    // [宝物] 钢盾
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    MTGame.playerBean_1.setDefend(MTGame.playerBean_1.getDefend() + 30);
                    MsgUtil.displayMessage("得到 钢盾 防御加 30 ！");
                    break;
                case 80:    // [宝物] 星光盾
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    MTGame.playerBean_1.setDefend(MTGame.playerBean_1.getDefend() + 120);
                    MsgUtil.displayMessage("得到 星光盾 防御加 120 ！");
                    break;
                case 115:   // 可通过的护栏
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    break;
                case 119:   // 同 case 1:
                case 129:   // 同 case 1:
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    break;
                case 188:
                    if (ForecastUtil.forecast(MonsterData.monsterMap.get(id)).equals("???")
                            || Integer.parseInt(ForecastUtil.forecast(MonsterData.monsterMap.get(id))) >= playerBean_1.getHp()) {
                        return;
                    } else {
                        new BattleUtil(id, x, y);
                    }
                    break;
                case 202:   // [宝物] 炎之灵杖
                    MsgUtil.displayMessage("得到 炎之灵杖");
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    break;
                case 203:   // [宝物] 心之灵杖
                    MsgUtil.displayMessage("得到 心之灵杖");
                    LvMap[currentFloor][y][x] = 0;
                    playerBean_1.move(x, y);
                    break;
                case 301:   // 22层 到 24层
                    currentFloor += 2;
                    playerBean_1.move(5, 1);
                    break;
                case 302:   // 22层 到 25层
                    currentFloor += 3;
                    playerBean_1.move(1, 5);
                    break;
                case 303:   // 24层 到 22层
                    currentFloor -= 2;
                    playerBean_1.move(5, 9);
                    break;
                case 304:   // 25层 到 22层
                    currentFloor -= 3;
                    playerBean_1.move(9, 5);
                    break;
                case 305:   // 24层 到 26层
                    currentFloor += 2;
                    playerBean_1.move(5, 10);
                    break;
     * 
     */
}

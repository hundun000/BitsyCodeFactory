package hundun.tool.factory.bitsy.tower;

import java.util.List;
import java.util.stream.Collectors;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import hundun.tool.factory.bitsy.tower.TowerConfig.TradeConfig;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/05/10
 */
public class TowerBitsyNpcModel implements IBitsyCodeProvider<GameDataBuilder>{
    static String letVarTradeConfirmed = "let_trade_confirmed";
    static String letVarTradeCanAfford = "let_trade_can_afford";
    //static String checkComfirmedNormalTradeDialogId = "fun_checkComfirmedNormalTrade";
    
    public enum NpcType {
        NO_TRADE_ONCE_TALK,
        ONCE_TRADE,
        ALWAYS_TRADE,
        ;
    }
    
    /**
     *  e.g. 
        DLG dlg_starterFaery
        """
        Hi, see you later.
        {eraseAllNow "SPR, spr_starterFaery, room_floor1"}
        """
        NAME dlg_starterFaery
     */
    static String noTradeDialogTemplate = ""
            + "DLG #dlgId#\n"
            + "\"\"\"\n"
            + "#talks#"
            + "#leaveControl#"
            + "\"\"\"\n"
            + "NAME #dlgId#"
            ;
    
    /**
     *  e.g. 
        DLG dlg_tradeFaeryStart
        """
        I'm finding the [money_icon]x1, can you help me? Give it to me and I will improve your power.
        {
          - member_player_money > 1 ?
            let_trade_can_afford == 1
          - else   
            let_trade_can_afford == 0
        }{
          - let_trade_can_afford == 1 ?
            Do you want to pay [money_icon]x1 for [ATK_icon]x100 & [DEF_icon]x100?(jump "dlg_tradeFaeryAsk")
          - else
            You can't afford the cost [money_icon]x1 for [ATK_icon]x100 & [DEF_icon]x100.
        }
        """
        NAME dlg_tradeFaeryStart
     */
    static String onceTradeStartDialogTemplate = ""
            + "DLG #onceTradeStartDialogId#\n"
            + "\"\"\"\n"
            + "#talks#"
            + "#calculateIsCanAfford#"
            + "{\n"
            + "  - #letVarTradeCanAfford# ?\n"
            + "    Do you want to pay #costText# for #gainText#?(jump \"#onceTradeAskDialogId#\")\n"
            + "  - else\n"
            + "    You can't afford the cost #costText# for #gainText#.\n"
            + "}\n"
            + "\"\"\"\n"
            + "NAME #onceTradeStartDialogId#"
            ;
    
    /**
     * 
        DLG dlg_tradeFaeryAsk
        """
        {choice
          - Yes
            {let_trade_confirmed == 1}
          - No
            {let_trade_confirmed == 0}
        }(jump "dlg_tradeFaeryCheckComfirmed")
        """
        NAME dlg_tradeFaeryAsk
     */
    static String onceTradeAskDialogTemplate = ""
            + "DLG #onceTradeAskDialogId#\n"
            + "\"\"\"\n"
            + "{choice\n"
            + "  - Yes\n"
            + "    {#letVarConfirmd# = 1}\n"
            + "  - No\n"
            + "    {#letVarConfirmd# = 0}\n"
            + "}(jump \"#checkComfirmedNormalTradeDialogId#\")"
            + "\"\"\"\n"
            + "NAME #onceTradeAskDialogId#"
            ; 
    
    /**
     * 
        DLG dlg_tradeFaeryCheckComfirmed
        """
        {
          - let_trade_confirmed == 1 ?
            {member_player_money = member_player_money - 1}
            {member_player_ATK = member_player_ATK + 100}
            {member_player_DEF = member_player_DEF + 100}
            Trade done.{eraseAllNow "SPR, spr_tradeFaery, room_floor1"}
          - No
            You choose not to trade.
        }
        """
        NAME dlg_tradeFaeryCheckComfirmed
     */
    static String onceTradeCheckComfirmedDialogTemplate = ""
            + "DLG #onceTradeCheckComfirmedDialogId#\n"
            + "\"\"\"\n"
            + "{\n"
            + "  - #letVarConfirmd# == 1 ?\n"
            + "    #costModifyCode##gainModifyCode#\n"
            + "    Trade done.#leaveControl#(jump \"fun_updateUI_all\")\n"
            + "  - else\n"
            + "    You choose not to trade.\n"
            + "}\n"
            + "\"\"\"\n"
            + "NAME #onceTradeCheckComfirmedDialogId#"
            ;
    
    @Setter
    String bitsyIdBase;
    @Setter
    String roomId;
    @Setter
    String frameCode;
    @Setter
    List<String> talks;
    @Setter
    TradeConfig tradeConfig;
    @Setter
    NpcType type;
    
    private String getSprId() {
        return "spr_" + bitsyIdBase;
    }
    
    private String getLeaveControlCode() {
        return String.format("{eraseAllNow \"SPR, %s, %s\"}", getSprId(), roomId);
    }
    
    private String getTalkCode() {
        return talks.stream().collect(Collectors.joining("\n"));
    }
    
    private String getTradeCostText() {
        if (tradeConfig.getCosts() == null) {
            return "nothing";
        } else {
            return tradeConfig.getCosts().stream()
                    .map(entry -> {
                        if (entry.getAmount() != null) {
                            return "{printTile \"" + entry.getBitsyIconId() + "\"}x" + entry.getAmount();
                        } else {
                            return "the {printTile \"" + entry.getBitsyIconId() + "\"}";
                        }  
                    })
                    .collect(Collectors.joining(" & "))
                    ;
        }

    }
    
    public void appendNoTradeDialog(GameDataBuilder gameDataBuilder) {
        var dlgId = "dlg_" + bitsyIdBase;
        var text = noTradeDialogTemplate
                .replace("#dlgId#", dlgId)
                .replace("#talks#", getTalkCode())
                .replace("#leaveControl#", getLeaveControlCode())
                ;
        gameDataBuilder.getDialogPartBuilder().append(providerComment()).append(text);
    }
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        
        
    }
}

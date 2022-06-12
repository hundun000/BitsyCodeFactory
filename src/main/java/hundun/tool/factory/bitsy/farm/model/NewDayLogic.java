package hundun.tool.factory.bitsy.farm.model;

import java.util.List;

import hundun.tool.factory.bitsy.IBitsyCodeProvider;
import hundun.tool.factory.bitsy.farm.GameDataBuilder;
import hundun.tool.factory.bitsy.farm.model.WildSlotModel.WildSlotInstanceInfo;

/**
 * @author hundun
 * Created on 2022/06/16
 */
public class NewDayLogic implements IBitsyCodeProvider<GameDataBuilder>{
    
    static String newDayLogicPart2DialogTemplate = ""
            + "DLG dlg_newDayLogic_part2\n"
            + "#wildSlotsPart2Codes#(jump \"dlg_newDayLogic_part3\")\n"
            + "NAME dlg_newDayLogic_part2\n"
            ;
    
    static String newDayLogicPart3DialogTemplate = ""
            + "DLG dlg_newDayLogic_part3\n"
            + "#wildSlotsPart3Codes#"
            + "NAME dlg_newDayLogic_part3\n"
            ;
    
    @Override
    public void appendAsBitsyCode(GameDataBuilder gameDataBuilder) {
        gameDataBuilder.getWildSlotModels().values().forEach(wildSlotModel -> appendNewDayRandomDialog(gameDataBuilder, wildSlotModel));
    }
    
    public void appendNewDayRandomDialog(GameDataBuilder gameDataBuilder, WildSlotModel wildSlotModel) {
        List<WildSlotInstanceInfo> instanceInfos = gameDataBuilder.getWildSlotInstancesMap().get(wildSlotModel.getGameId());
        StringBuilder wildSlotsPart2Codes = new StringBuilder();
        StringBuilder wildSlotsPart3Codes = new StringBuilder();
        for (var instanceInfo : instanceInfos) {
            var baseId = WildSlotModel.toBaseId(wildSlotModel.getGameId(), instanceInfo);
            var stateVarId = WildSlotModel.toStateVarId(baseId);
            var sprId = WildSlotModel.toInstanceSprId(baseId);
            var protytypeEmptySpriteId = WildSlotModel.toEmptySprId(wildSlotModel.getGameId());
            var protytypeHarvestSpriteId = WildSlotModel.toHarvestSprId(wildSlotModel.getGameId());
            wildSlotsPart2Codes.append("{#stateVarId# = (jsNow \"Math.floor(Math.random() * (2 - 0)) + 0\")}".replace("#stateVarId#", stateVarId))
                    .append("\n");
            wildSlotsPart3Codes.append(
                            (""
                            + "{\n"
                            + "  - #stateVarId# > 0 ?\n"
                            + "    (image \"SPR, #sprId#, #harvestSprId#\")\n"
                            + "  - else ?\n"
                            + "    (image \"SPR, #sprId#, #emptySprId#\")\n"
                            + "}"
                            )
                            .replace("#stateVarId#", stateVarId)
                            .replace("#sprId#", sprId)
                            .replace("#emptySprId#", protytypeEmptySpriteId)
                            .replace("#harvestSprId#", protytypeHarvestSpriteId)
                    )
                    .append("\n");
        }
        var newDayLogicPart2Dialog = newDayLogicPart2DialogTemplate.replace("#wildSlotsPart2Codes#", wildSlotsPart2Codes.toString());
        gameDataBuilder.getDialogPartBuilder().append(providerComment()).append(newDayLogicPart2Dialog).append("\n");
        var newDayLogicPart3Dialog = newDayLogicPart3DialogTemplate.replace("#wildSlotsPart3Codes#", wildSlotsPart3Codes.toString());
        gameDataBuilder.getDialogPartBuilder().append(providerComment()).append(newDayLogicPart3Dialog).append("\n");
    }

}

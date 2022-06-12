package hundun.tool.factory.bitsy.farm.room;

import lombok.Getter;
import lombok.Setter;

/**
 * @author hundun
 * Created on 2022/05/25
 */
public class BaseRoom {

    public static int playArea_X_offset = 0;
    public static int playArea_Y_offset = 0;

    @Setter
    @Getter
    String roomId;
    @Getter
    @Setter
    String gameId;
}

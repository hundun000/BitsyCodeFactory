package hundun.tool.factory.bitsy;

import hundun.tool.factory.bitsy.farm.GameDataBuilder;

/**
 * @author hundun
 * Created on 2022/06/16
 */
public interface IBitsyCodeProvider<T extends AbstractGameDataBuilder> {
    public void appendAsBitsyCode(T gameDataBuilder);
    public default String providerComment() {
        return providerComment(getClass());
    }
    public static String providerComment(Class<?> clazz) {
        return "# generated from " + clazz.getSimpleName() + "\n";
    }
}

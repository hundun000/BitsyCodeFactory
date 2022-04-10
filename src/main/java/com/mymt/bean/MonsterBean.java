package com.mymt.bean;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * MonsterBean 实体类
 * <p>
 * 怪物类。构建怪物实体数据
 *
 * @author ZYY
 */
@Data
@AllArgsConstructor
public class MonsterBean {

    private int id;         // Deprecated
    private int hp;         // 生命值
    private int attack;     // 攻击力
    private int defend;     // 防御力
    private int money;      // 金钱
    private int exp;        // 经验
    private String name;    // 怪物名

}

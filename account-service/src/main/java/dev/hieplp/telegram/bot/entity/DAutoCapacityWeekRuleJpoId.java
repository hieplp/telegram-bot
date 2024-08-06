package dev.hieplp.telegram.bot.entity;

import lombok.*;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;


/**
 * Auto generated class
 * <p>
 * 자동생성 프로그램 버전 : 1.0.0
 * 생성일시 :  2024-08-01 10:09:34.484
 *
 * @FileName : 클래스에 대한 한글 명칭
 * Change history
 * @수정날짜;SCR_NO;수정자;수정내용
 * @2024-08-01 10:09:34.484;00000;홍길동;최초생성
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DAutoCapacityWeekRuleJpoId implements Serializable {
    private String companyCode;
    private ZonedDateTime hopeTappingDate;
    private String orderProductGroupCode;
    private String works;


//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (o == null || getClass() != o.getClass()) return false;
//        DAutoCapacityWeekRuleJpoId that = (DAutoCapacityWeekRuleJpoId) o;
//        return Objects.equals(companyCode, that.companyCode)
//                && hopeTappingDate.isEqual(that.hopeTappingDate)
//                && Objects.equals(orderProductGroupCode, that.orderProductGroupCode)
//                && Objects.equals(works, that.works);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(companyCode, hopeTappingDate, orderProductGroupCode, works);
//    }
}
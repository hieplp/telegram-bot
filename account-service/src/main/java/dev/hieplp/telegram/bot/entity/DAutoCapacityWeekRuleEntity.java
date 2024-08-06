package dev.hieplp.telegram.bot.entity;

import lombok.*;

import java.sql.Timestamp;
import java.time.ZonedDateTime;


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
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DAutoCapacityWeekRuleEntity   {
    private String companyCode;
    private String works;
    private String orderProductGroupCode;
    private ZonedDateTime hopeTappingDate;
    private String activeFlag;
    private String archiveCompletedFlag;
    private String archivedEmployeeNum;
    private Timestamp archivedTimestamp;
    private String archiveProgramId;
}
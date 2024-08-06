package dev.hieplp.telegram.bot.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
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
@Entity(name = "DAutoCapacityWeekRuleJpo")
@IdClass(DAutoCapacityWeekRuleJpoId.class)
public class DAutoCapacityWeekRuleJpo {
    @Id
    @Column(name = "GCS_COMP_CODE")
    private String companyCode;
    @Id
    @Column(name = "WORKS_CODE")
    private String works;
    @Id
    @Column(name = "ORD_PDT_ITP_CD_N")
    private String orderProductGroupCode;
    @Id
    @Column(name = "OE_HOPE_DT")
    private ZonedDateTime hopeTappingDate;
    @Column(name = "ACTIVE_FLAG")
    private String activeFlag;
    @Column(name = "ARCHIVE_COMPLETED_FLAG")
    private String archiveCompletedFlag;
    @Column(name = "ARCHIVED_EMPLOYEE_NUM")
    private String archivedEmployeeNum;
    @Column(name = "ARCHIVED_TIMESTAMP")
    private Timestamp archivedTimestamp;
    @Column(name = "ARCHIVE_PROGRAM_ID")
    private String archiveProgramId;
}


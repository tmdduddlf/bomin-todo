package com.bomin.todo.premiumcalc.service;

import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateRequestDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.ConfigResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CoverageAmountResultDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.TreatyConfigDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.TreatyJoinAmountDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PremiumCalculatorService {

    /**
     * 설명: 화면 진입 시 필요한 특약 기준 데이터판을 돌려준다.
     * 기능: 프론트가 그룹/보장/기본금액/선택지를 렌더링할 수 있도록 config 구성.
     * 예시: cd1(암보장1, 기본 1000), cd2(암보장2, 기본 2000) 같은 목록 반환.
     */
    public ConfigResponseDto loadConfig() {
        // config 응답 객체를 만든다.
        ConfigResponseDto response = new ConfigResponseDto();
        // 화면 기준 데이터판을 응답에 넣는다.
        response.setTreaties(baseTreaties());
        // 완성된 config를 반환한다.
        return response;
    }

    /**
     * 설명: 특약별 가입금액을 받아 부모-자식 규칙을 반영해 최종 보험료를 계산한다.
     * 기능:
     * 1) 요청값 반영
     * 2) 허용 금액 옵션 정규화
     * 3) 부모특약 규칙 적용
     * 4) 결과 DTO 구성
     * 예시:
     * - 입력: cd1=0, cd2=3000(자식)
     * - 처리: cd2는 부모(cd1) 미가입이므로 0으로 조정 + warning 추가
     * - 출력: coverageResults에서 cd2 제외, 월보험료는 조정된 합계 기준 계산
     */
    public CalculateResponseDto calculate(CalculateRequestDto request) {
        // 설명: 계산 기준이 되는 서버 고정 특약판
        // 기능: 코드 유효성/선택지 검증/결과 구성의 단일 기준
        List<TreatyConfigDto> base = baseTreaties(); // 기본 특약판을 조회한다.

        // 설명: cd로 빠르게 조회하기 위한 인덱스 맵
        // 기능: O(1) 조회로 부모/설정 접근 단순화
        Map<String, TreatyConfigDto> byCd = indexByCd(base); // cd -> 특약설정 맵을 만든다.

        // 설명: 실제 계산에 쓸 선택 금액판
        // 기능: 초기값은 defaultJoinAmount, 이후 요청 payload가 덮어씀
        // 예시: 초깃값 {cd1:1000, cd2:2000} -> 요청 후 {cd1:1500, cd2:0}
        Map<String, Integer> selectedAmounts = new LinkedHashMap<String, Integer>(); // 계산 중 사용할 선택 금액판
        int i; // for-loop 인덱스
        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto item = base.get(i); // i번째 기본 특약
            selectedAmounts.put(item.getCd(), item.getDefaultJoinAmount()); // 기본 가입금액으로 초기화
        }

        // 설명: 화면에서 보낸 선택값을 기본값 위에 반영
        // 기능: 알 수 없는 cd는 무시, 음수는 0으로 보정
        if (request != null) {
            List<TreatyJoinAmountDto> payload = request.getTreatyJoinAmounts(); // 화면에서 넘어온 선택값 리스트
            int j; // payload loop 인덱스
            for (j = 0; j < payload.size(); j++) {
                TreatyJoinAmountDto input = payload.get(j); // j번째 입력값
                if (!byCd.containsKey(input.getCd())) {
                    continue; // 알 수 없는 특약코드는 무시
                }
                selectedAmounts.put(input.getCd(), Math.max(0, input.getJoinAmount())); // 음수 방지 후 덮어쓰기
            }
        }

        // 설명: 사용자 입력이 허용 선택지와 다를 때 정규화
        // 기능: "이상치" 금액을 가장 가까운 아래 허용값으로 자동 교정
        // 예시: cd1 옵션이 [0,500,1000,1500], 입력이 1300이면 1000으로 조정
        List<String> warnings = new ArrayList<String>(); // 사용자 안내 메시지 누적 리스트
        for (Map.Entry<String, Integer> entry : selectedAmounts.entrySet()) {
            String cd = entry.getKey(); // 특약 코드
            int amount = entry.getValue(); // 현재 선택금액
            TreatyConfigDto cfg = byCd.get(cd); // 코드에 해당하는 설정
            int normalized = normalizeAmount(amount, cfg.getSelectableJoinAmounts()); // 허용값으로 보정
            if (normalized != amount) {
                warnings.add(cd + "는 허용 옵션이 아니라 " + normalized + "만원으로 조정되었습니다."); // 사용자 안내 추가
                selectedAmounts.put(cd, normalized); // 보정값으로 대체
            }
        }

        // 설명: 부모-자식 특약 제약 적용 단계
        // 기능: 부모가 0이면 자식은 0만 허용
        // 예시: cd4=0일 때 자식 cd5=5000으로 와도 0으로 강제
        for (Map.Entry<String, Integer> entry : selectedAmounts.entrySet()) {
            String cd = entry.getKey(); // 현재 특약 코드
            TreatyConfigDto cfg = byCd.get(cd); // 현재 특약 설정
            String parentCd = cfg.getParentCd(); // 부모 특약 코드
            if (parentCd == null || parentCd.trim().length() == 0) {
                continue; // 부모가 없는 특약은 통과
            }
            int parentAmount = selectedAmounts.containsKey(parentCd) ? selectedAmounts.get(parentCd) : 0; // 부모 현재 금액
            int currentAmount = entry.getValue(); // 자식 현재 금액
            if (parentAmount <= 0 && currentAmount > 0) {
                selectedAmounts.put(cd, 0); // 부모 미가입이면 자식을 0으로 강제
                warnings.add(cd + "는 부모특약(" + parentCd + ") 가입 후 선택 가능합니다. 0만원으로 변경되었습니다."); // 변경 사유 안내
            }
        }

        // 설명: 프론트 렌더링용 결과 조립 단계
        // 기능: 적용값 목록(applied), 화면표시 목록(coverageResults), 합계/보험료 계산
        // 예시: joinAmount=0 항목은 coverageResults에서 제외되어 화면이 단순해짐
        List<TreatyJoinAmountDto> appliedSelections = new ArrayList<TreatyJoinAmountDto>(); // 서버 확정 특약별 금액
        List<CoverageAmountResultDto> coverageResults = new ArrayList<CoverageAmountResultDto>(); // 화면에 보여줄 결과행

        int totalJoinAmount = 0; // 총 가입금액 합계(만원)
        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto cfg = base.get(i); // i번째 특약 기준정보
            int joinAmount = selectedAmounts.get(cfg.getCd()); // 최종 적용된 가입금액

            TreatyJoinAmountDto selected = new TreatyJoinAmountDto(); // applied row 생성
            selected.setCd(cfg.getCd()); // 코드 세팅
            selected.setJoinAmount(joinAmount); // 금액 세팅
            appliedSelections.add(selected); // 리스트에 추가

            if (joinAmount > 0) {
                CoverageAmountResultDto row = new CoverageAmountResultDto(); // 화면 결과 row 생성
                row.setGroupName(cfg.getGroupName()); // 그룹명
                row.setCoverageName(cfg.getCoverageName()); // 보장명
                row.setTreatyName(cfg.getTreatyName()); // 특약명
                row.setCd(cfg.getCd()); // 특약코드
                row.setJoinAmount(joinAmount); // 최종 가입금액
                coverageResults.add(row); // 결과목록에 추가
            }
            totalJoinAmount += joinAmount; // 합계 누적
        }

        CalculateResponseDto response = new CalculateResponseDto(); // 최종 응답 DTO 생성
        response.setTotalJoinAmount(totalJoinAmount); // 총 가입금액 세팅
        response.setMonthlyPremium(calculateMonthlyPremium(totalJoinAmount)); // 월보험료 계산값 세팅
        response.setWarnings(warnings); // 안내 메시지 세팅
        response.setAppliedTreatyJoinAmounts(appliedSelections); // 최종 적용 금액판 세팅
        response.setCoverageResults(coverageResults); // 화면 결과 리스트 세팅
        return response; // 계산 완료 응답 반환
    }

    /**
     * 설명: 단순 월보험료 산식.
     * 기능: 총 가입금액(만원) * 120원.
     * 예시: 총 23000만원 -> 2,760,000원.
     */
    private int calculateMonthlyPremium(int totalJoinAmount) {
        return totalJoinAmount * 120; // 목 계산식: 만원 단위 합계 x 120원
    }

    /**
     * 설명: 입력 금액을 허용 선택지로 맞추는 보정 함수.
     * 기능: 입력값 이하인 최대 옵션으로 내림 보정.
     * 예시: options=[0,1000,2000], amount=1700 -> 1000.
     */
    private int normalizeAmount(int amount, List<Integer> options) {
        if (options == null || options.isEmpty()) {
            return amount; // 선택지가 없으면 입력값 그대로 사용
        }
        List<Integer> sorted = new ArrayList<Integer>(options); // 원본 훼손 방지를 위해 복사
        Collections.sort(sorted); // 오름차순 정렬
        int normalized = sorted.get(0); // 기본값은 최소 옵션
        int i; // loop 인덱스
        for (i = 0; i < sorted.size(); i++) {
            int option = sorted.get(i); // 현재 옵션값
            if (option <= amount) {
                normalized = option; // amount 이하 최대값으로 계속 갱신
            }
        }
        return normalized; // 최종 보정값 반환
    }

    /**
     * 설명: 특약코드(cd) 기준 인덱스 생성.
     * 기능: 반복 탐색 대신 맵 조회를 사용해 계산 로직 단순화.
     * 예시: map.get("cd4")로 사망보장1 설정 즉시 조회.
     */
    private Map<String, TreatyConfigDto> indexByCd(List<TreatyConfigDto> base) {
        Map<String, TreatyConfigDto> map = new LinkedHashMap<String, TreatyConfigDto>(); // 결과 맵
        int i; // loop 인덱스
        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto item = base.get(i); // i번째 특약
            map.put(item.getCd(), item); // cd를 키로 저장
        }
        return map; // 인덱스 맵 반환
    }

    /**
     * 설명: 계산기의 베이스 데이터판.
     * 기능: 화면 표시, 선택지 검증, 부모-자식 제약을 한 번에 정의.
     * 예시: cd2/cd3은 parentCd="cd1"이므로 cd1 가입이 선행조건.
     */
    private List<TreatyConfigDto> baseTreaties() {
        List<TreatyConfigDto> rows = new ArrayList<TreatyConfigDto>(); // 베이스 데이터 리스트
        rows.add(item(1, "cd1", "암그룹", "암보장1", "암특약1", 1000, null, amounts(0, 500, 1000, 1500, 2000, 3000))); // 부모 없음
        rows.add(item(2, "cd2", "암그룹", "암보장2", "암특약2", 2000, "cd1", amounts(0, 1000, 1500, 2000, 2500, 3000))); // 부모 cd1
        rows.add(item(3, "cd3", "암그룹", "암보장3", "암특약3", 3000, "cd1", amounts(0, 1000, 2000, 3000, 4000, 5000))); // 부모 cd1
        rows.add(item(4, "cd4", "사망그룹", "사망보장1", "사망특약1", 5000, null, amounts(0, 3000, 5000, 7000, 9000))); // 부모 없음
        rows.add(item(5, "cd5", "사망그룹", "사망보장2", "사망특약2", 5000, "cd4", amounts(0, 3000, 5000, 7000, 9000))); // 부모 cd4
        rows.add(item(6, "cd6", "사망그룹", "사망보장3", "사망특약3", 7000, "cd4", amounts(0, 5000, 7000, 9000, 12000))); // 부모 cd4
        return rows; // 구성 완료한 베이스 리스트 반환
    }

    /**
     * 설명: 특약 1건을 DTO로 만드는 헬퍼.
     * 기능: baseTreaties 선언부를 짧고 읽기 쉽게 유지.
     * 예시: item(1,"cd1","암그룹","암보장1","암특약1",1000,null,[...])
     */
    private TreatyConfigDto item(int id,
                                 String cd,
                                 String groupName,
                                 String coverageName,
                                 String treatyName,
                                 int defaultJoinAmount,
                                 String parentCd,
                                 List<Integer> selectableJoinAmounts) {
        TreatyConfigDto row = new TreatyConfigDto();
        row.setId(id); // 내부 ID 세팅
        row.setCd(cd); // 특약 코드 세팅
        row.setGroupName(groupName); // 그룹명 세팅
        row.setCoverageName(coverageName); // 보장명 세팅
        row.setTreatyName(treatyName); // 특약명 세팅
        row.setDefaultJoinAmount(defaultJoinAmount); // 기본 가입금액 세팅
        row.setParentCd(parentCd); // 부모 코드 세팅
        row.setSelectableJoinAmounts(selectableJoinAmounts); // 선택지 세팅
        return row; // 완성된 특약 설정 반환
    }

    /**
     * 설명: 가변 인자를 List<Integer>로 변환하는 헬퍼.
     * 기능: 선택지 배열 선언을 간결하게 작성.
     * 예시: amounts(0, 500, 1000) -> [0, 500, 1000]
     */
    private List<Integer> amounts(int... values) {
        List<Integer> options = new ArrayList<Integer>(); // 결과 리스트
        int i; // loop 인덱스
        for (i = 0; i < values.length; i++) {
            options.add(values[i]); // 가변 인자 값을 리스트로 추가
        }
        return options; // 선택지 리스트 반환
    }
}

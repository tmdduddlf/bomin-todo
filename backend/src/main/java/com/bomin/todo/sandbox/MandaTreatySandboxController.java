package com.bomin.todo.sandbox;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sandbox/manda-treaty")
public class MandaTreatySandboxController {

    // 화면에서 바로 실행할 샌드박스 기본 데이터를 내려준다.
    @GetMapping("/seed")
    public Map<String, Object> seed() {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> mandaTreatyMap = new LinkedHashMap<>();
        List<Object> treatyList = new ArrayList<>();
        List<Object> userChangedTreatyList = new ArrayList<>();

        mandaTreatyMap.put("1", Arrays.asList(2));
        mandaTreatyMap.put("2", Arrays.asList(1));
        mandaTreatyMap.put("62", Arrays.asList(63));
        mandaTreatyMap.put("63", Arrays.asList(62));

        treatyList.add(treaty(1, "상해입원", true, 1000));
        treatyList.add(treaty(2, "상해수술", true, 1000));
        treatyList.add(treaty(62, "암진단", false, 0));
        treatyList.add(treaty(63, "암수술", false, 0));

        userChangedTreatyList.add(userChange(1, false, 0));
        userChangedTreatyList.add(userChange(62, true, 3000));

        result.put("mandaTreatyMap", mandaTreatyMap);
        result.put("treatyList", treatyList);
        result.put("userChangedTreatyList", userChangedTreatyList);

        return result;
    }

    // 특약 한 줄 데이터를 만든다.
    private Map<String, Object> treaty(int treatyId, String treatyName, boolean enabled, int joinAmount) {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("treatyId", treatyId);
        result.put("treatyName", treatyName);
        result.put("enabled", enabled);
        result.put("joinAmount", joinAmount);

        return result;
    }

    // 사용자가 바꾸려는 특약 데이터를 만든다.
    private Map<String, Object> userChange(int treatyId, boolean enabled, int joinAmount) {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("treatyId", treatyId);
        result.put("enabled", enabled);
        result.put("joinAmount", joinAmount);

        return result;
    }
}

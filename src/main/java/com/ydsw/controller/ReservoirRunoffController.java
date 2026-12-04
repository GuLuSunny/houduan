package com.ydsw.controller;

import com.fengwenyi.api.result.ResultTemplate;
import com.ydsw.dao.ReservoirRunoffMapper;
import com.ydsw.domain.ReservoirRunoff;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 三水库月径流接口（大屏径流折线图专用）
 *
 * 数据来自数据库表 tb_reservoir_runoff（PostgreSQL），
 * 按年份查询三门峡/小浪底/花园口三个水库的 12 个月径流量（亿m³），
 * 拼装为前端契约约定的 {months, series} 结构返回。
 *
 * 接口契约见前端项目《后端接口契约-径流.md》
 */
@Slf4j
@RestController
public class ReservoirRunoffController {

    @Autowired
    private ReservoirRunoffMapper reservoirRunoffMapper;

    private static final String[] MONTH_KEYS = {
            "1月", "2月", "3月", "4月", "5月", "6月",
            "7月", "8月", "9月", "10月", "11月", "12月"
    };

    /**
     * 查询某年三水库月度径流
     * 请求: { "year": 2025 }
     * 返回: { code:"SUCCESS", body:{ year, stations, months, series:[{name,data}] } }
     */
    @PostMapping(value = "/api/runoff/reservoirs")
    public ResultTemplate<Object> getReservoirRunoff(@RequestBody(required = false) Map<String, Object> requestBody) {
        try {
            int year = -1;
            if (requestBody != null && requestBody.get("year") != null) {
                try {
                    year = Integer.parseInt(String.valueOf(requestBody.get("year")).trim());
                } catch (NumberFormatException ignored) {
                }
            }
            if (year < 1900 || year > 2100) {
                return ResultTemplate.fail("请求格式错误：无效年份");
            }

            List<ReservoirRunoff> rows = reservoirRunoffMapper.selectByYear(year);
            if (rows == null || rows.isEmpty()) {
                return emptyResult(year);
            }

            List<Map<String, Object>> series = new ArrayList<>();
            for (ReservoirRunoff row : rows) {
                List<Double> values = new ArrayList<>();
                for (BigDecimal v : monthValues(row)) {
                    values.add(v == null ? 0.0 : v.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                }
                Map<String, Object> one = new LinkedHashMap<>();
                one.put("name", row.getStation());
                one.put("data", values);
                series.add(one);
            }

            List<String> stations = new ArrayList<>();
            for (Map<String, Object> s : series) {
                stations.add(String.valueOf(s.get("name")));
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("year", year);
            body.put("stations", stations);
            body.put("months", MONTH_KEYS);
            body.put("series", series);
            return ResultTemplate.success(body);
        } catch (Exception e) {
            log.error("[径流] 查询数据库异常", e);
            return ResultTemplate.fail("服务器内部错误");
        }
    }

    /** 取一行记录的 12 个月数值 */
    private List<BigDecimal> monthValues(ReservoirRunoff r) {
        List<BigDecimal> list = new ArrayList<>(12);
        list.add(r.getM1()); list.add(r.getM2()); list.add(r.getM3());
        list.add(r.getM4()); list.add(r.getM5()); list.add(r.getM6());
        list.add(r.getM7()); list.add(r.getM8()); list.add(r.getM9());
        list.add(r.getM10()); list.add(r.getM11()); list.add(r.getM12());
        return list;
    }

    /** 无数据返回（code 仍为 SUCCESS，series 为空，前端显示"暂无数据"） */
    private ResultTemplate<Object> emptyResult(int year) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("year", year);
        body.put("stations", new String[]{"三门峡", "小浪底", "花园口"});
        body.put("months", MONTH_KEYS);
        body.put("series", new ArrayList<>());
        return ResultTemplate.success(body);
    }
}

package com.gift.management.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gift.management.common.BizException;
import com.gift.management.dto.GiftIncomeDTO;
import com.gift.management.entity.GiftIncome;
import com.gift.management.mapper.GiftIncomeMapper;
import com.gift.management.service.GiftIncomeService;
import com.gift.management.vo.GiftIncomeVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 礼金收入服务实现类
 */
@Service
@RequiredArgsConstructor
public class GiftIncomeServiceImpl extends ServiceImpl<GiftIncomeMapper, GiftIncome> implements GiftIncomeService {

    private final GiftIncomeMapper giftIncomeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GiftIncomeVO addGiftIncome(GiftIncomeDTO dto) {
        GiftIncome entity = new GiftIncome();
        BeanUtils.copyProperties(dto, entity);
        // TODO: 设置创建人
        entity.setCreateBy(1L);
        entity.setUpdateBy(1L);
        giftIncomeMapper.insert(entity);
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GiftIncomeVO updateGiftIncome(Long id, GiftIncomeDTO dto) {
        GiftIncome entity = giftIncomeMapper.selectById(id);
        if (entity == null) {
            throw new BizException("记录不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        // TODO: 设置更新人
        entity.setUpdateBy(1L);
        giftIncomeMapper.updateById(entity);
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGiftIncome(Long id) {
        giftIncomeMapper.deleteById(id);
    }

    @Override
    public GiftIncomeVO getGiftIncomeById(Long id) {
        GiftIncome entity = giftIncomeMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertToVO(entity);
    }

    @Override
    public IPage<GiftIncomeVO> getGiftIncomePage(Integer current, Integer size,
            LocalDate startDate, LocalDate endDate,
            String guestName, String relationship,
            Integer paymentType, String receiver,
            Long projectId) {
        Page<GiftIncome> page = new Page<>(current, size);
        IPage<GiftIncome> entityPage = giftIncomeMapper.selectGiftIncomePage(page,
                startDate, endDate, guestName, relationship, paymentType, receiver, projectId);

        return entityPage.convert(this::convertToVO);
    }

    @Override
    public Map<String, Object> getTodayStatistics(Long projectId) {
        Map<String, Object> result = new HashMap<>();
        result.put("amount", giftIncomeMapper.sumTodayIncome(projectId));
        result.put("count", giftIncomeMapper.countTodayIncome(projectId));
        return result;
    }

    @Override
    public Map<String, Object> getTotalStatistics(Long projectId) {
        Map<String, Object> result = new HashMap<>();
        result.put("amount", giftIncomeMapper.sumTotalIncome(projectId));
        result.put("count", giftIncomeMapper.countTotalIncome(projectId));
        return result;
    }

    @Override
    public List<Map<String, Object>> statisticsByPaymentType(Long projectId) {
        return giftIncomeMapper.statisticsByPaymentType(projectId);
    }

    @Override
    public List<Map<String, Object>> statisticsByRelationship(Long projectId) {
        return giftIncomeMapper.statisticsByRelationship(projectId);
    }

    @Override
    public void exportExcel(LocalDate startDate, LocalDate endDate,
            String guestName, String relationship,
            Integer paymentType, String receiver,
            HttpServletResponse response) throws IOException {
        // 查询数据（不分页，导出全部）
        List<GiftIncome> list = giftIncomeMapper.selectListForExport(
                startDate, endDate, guestName, relationship, paymentType, receiver);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("礼金收入");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"序号", "记录时间", "客人姓名", "关系", "金额", "支付方式", "经手人", "备注"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (GiftIncome item : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(rowNum - 1);
            row.createCell(1).setCellValue(item.getRecordTime() != null ? item.getRecordTime().format(formatter) : "");
            row.createCell(2).setCellValue(item.getGuestName());
            row.createCell(3).setCellValue(item.getRelationship());
            row.createCell(4).setCellValue(item.getAmount() != null ? item.getAmount().doubleValue() : 0);
            row.createCell(5).setCellValue(getPaymentTypeName(item.getPaymentType()));
            row.createCell(6).setCellValue(item.getReceiver());
            row.createCell(7).setCellValue(item.getRemark());
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // 设置响应头
        String filename = URLEncoder.encode("礼金收入_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);

        // 写入响应流
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 实体转换为VO
     */
    private GiftIncomeVO convertToVO(GiftIncome entity) {
        GiftIncomeVO vo = new GiftIncomeVO();
        BeanUtils.copyProperties(entity, vo);
        // 设置支付方式名称
        vo.setPaymentTypeName(getPaymentTypeName(entity.getPaymentType()));
        return vo;
    }

    /**
     * 获取支付方式名称
     */
    private String getPaymentTypeName(Integer paymentType) {
        if (paymentType == null) return "未知";
        return switch (paymentType) {
            case 1 -> "现金";
            case 2 -> "微信";
            case 3 -> "支付宝";
            case 4 -> "其他";
            default -> "未知";
        };
    }
}

package com.gift.management.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gift.management.common.BizException;
import com.gift.management.dto.ExpenseDTO;
import com.gift.management.entity.Expense;
import com.gift.management.entity.ExpenseCategory;
import com.gift.management.mapper.ExpenseCategoryMapper;
import com.gift.management.mapper.ExpenseMapper;
import com.gift.management.service.ExpenseService;
import com.gift.management.vo.ExpenseVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 办事支出服务实现类
 */
@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl extends ServiceImpl<ExpenseMapper, Expense> implements ExpenseService {

    private final ExpenseMapper expenseMapper;
    private final ExpenseCategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpenseVO addExpense(ExpenseDTO dto) {
        Expense entity = new Expense();
        BeanUtils.copyProperties(dto, entity);
        // TODO: 设置创建人
        entity.setCreateBy(1L);
        entity.setUpdateBy(1L);
        expenseMapper.insert(entity);
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpenseVO updateExpense(Long id, ExpenseDTO dto) {
        Expense entity = expenseMapper.selectById(id);
        if (entity == null) {
            throw new BizException("记录不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        // TODO: 设置更新人
        entity.setUpdateBy(1L);
        expenseMapper.updateById(entity);
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        expenseMapper.deleteById(id);
    }

    @Override
    public ExpenseVO getExpenseById(Long id) {
        Expense entity = expenseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertToVO(entity);
    }

    @Override
    public IPage<ExpenseVO> getExpensePage(Integer current, Integer size,
            LocalDate startDate, LocalDate endDate,
            String purpose, Long categoryId,
            String payee, Integer paymentMethod,
            Long projectId) {
        Page<Expense> page = new Page<>(current, size);
        IPage<Expense> entityPage = expenseMapper.selectExpensePage(page,
                startDate, endDate, purpose, categoryId, payee, paymentMethod, projectId);

        return entityPage.convert(this::convertToVO);
    }

    @Override
    public Map<String, Object> getTodayStatistics(Long projectId) {
        Map<String, Object> result = new HashMap<>();
        result.put("amount", expenseMapper.sumTodayExpense(projectId));
        result.put("count", expenseMapper.countTodayExpense(projectId));
        return result;
    }

    @Override
    public Map<String, Object> getTotalStatistics(Long projectId) {
        Map<String, Object> result = new HashMap<>();
        result.put("amount", expenseMapper.sumTotalExpense(projectId));
        result.put("count", expenseMapper.countTotalExpense(projectId));
        return result;
    }

    @Override
    public List<Map<String, Object>> statisticsByCategory(Long projectId) {
        return expenseMapper.statisticsByCategory(projectId);
    }

    @Override
    public void exportExcel(LocalDate startDate, LocalDate endDate,
            String purpose, Long categoryId,
            String payee, Integer paymentMethod,
            HttpServletResponse response) throws IOException {
        // 查询数据（不分页，导出全部）
        List<Expense> list = expenseMapper.selectListForExport(
                startDate, endDate, purpose, categoryId, payee, paymentMethod);

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("办事支出");

        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"序号", "支出时间", "用途", "分类", "金额", "支付方式", "领用人", "备注"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (Expense item : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(rowNum - 1);
            row.createCell(1).setCellValue(item.getExpenseTime() != null ? item.getExpenseTime().format(formatter) : "");
            row.createCell(2).setCellValue(item.getPurpose());
            // 获取分类名称
            String categoryName = "";
            if (item.getCategoryId() != null) {
                ExpenseCategory category = categoryMapper.selectById(item.getCategoryId());
                if (category != null) {
                    categoryName = category.getCategoryName();
                }
            }
            row.createCell(3).setCellValue(categoryName);
            row.createCell(4).setCellValue(item.getAmount() != null ? item.getAmount().doubleValue() : 0);
            row.createCell(5).setCellValue(getPaymentMethodName(item.getPaymentMethod()));
            row.createCell(6).setCellValue(item.getPayee());
            row.createCell(7).setCellValue(item.getRemark());
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // 设置响应头
        String filename = URLEncoder.encode("办事支出_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);

        // 写入响应流
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 实体转换为VO
     */
    private ExpenseVO convertToVO(Expense entity) {
        ExpenseVO vo = new ExpenseVO();
        BeanUtils.copyProperties(entity, vo);
        // 设置支付方式名称
        vo.setPaymentMethodName(getPaymentMethodName(entity.getPaymentMethod()));
        // 设置分类名称
        if (entity.getCategoryId() != null) {
            ExpenseCategory category = categoryMapper.selectById(entity.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
        }
        return vo;
    }

    /**
     * 获取支付方式名称
     */
    private String getPaymentMethodName(Integer paymentMethod) {
        if (paymentMethod == null) return "未知";
        return switch (paymentMethod) {
            case 1 -> "现金";
            case 2 -> "转账";
            case 3 -> "刷卡";
            case 4 -> "其他";
            default -> "未知";
        };
    }
}

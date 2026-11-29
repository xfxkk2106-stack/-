package com.monitor.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.monitor.controller.ManageController;
import com.monitor.controller.ServerController;
import com.monitor.pojo.RoomBean;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExcelInputUtil {

    /*
     * 批量添加采集卡 （导入）
     * */
    public static List<List> readExcel(MultipartFile file) throws IOException {

        List<List> all = new ArrayList<>();         //返回值
        List<RoomBean> listAll = new ArrayList();     //存放Roombean
        List<String> error = new ArrayList();     //存放异常ID
        all.add(listAll);
        all.add(error);

        //判断文件是否为空
        if (file.isEmpty()) {
            return null;
        }

        //获取文件的 名称
        String fileName = file.getOriginalFilename();

        //创建输入流
        InputStream is = null;

        //获取文件的输入流 ( 有异常 已抛出 )
        is = file.getInputStream();

        //创建一个工作簿 .
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);       //获取工作簿中的第一张工作表

        // 获取表中的数据
        int rowCount = sheet.getPhysicalNumberOfRows(); //获取当前 有数据的行数

        //之所以从 1 开始, 是因为 第一行数据(标题)我们已经读取出来了
        for (int rowNum = 1; rowNum < rowCount; rowNum++) {
            Row rowData = sheet.getRow(rowNum);     //获取当前行
            if (rowData != null) {

                int cellCount = rowData.getPhysicalNumberOfCells();     //获取当前行中 有数据的列数
                //存放列值
                RoomBean roomBean = new RoomBean();
                //读取列
                for (int cellNUm = 0; cellNUm < cellCount; cellNUm++) {
                    Cell cell = rowData.getCell(cellNUm);       //获取当前行中的单元格
                    //匹配列的数据类型
                    if (cell != null) {
                        int cellType = cell.getCellType();      //获取当前单元格的类型
                        String cellValue = "";      //到最后 我们都是 使用 字符串的
//                        数据类型匹配 ( 其类型全部都是 字符串类型 )
                        switch (cellType) {
                            case HSSFCell.CELL_TYPE_STRING:     //字符串 如果是数字表示 则为 : "1"
                                cellValue = cell.getStringCellValue();      //直接输出即可
                                break;
                            case HSSFCell.CELL_TYPE_NUMERIC:    //数字类型 ( 日期 , 普通数字 )
                                //如果不是日期格式,防止数字过长 ( 如果过长,则使用科学计数法 )
                                cell.setCellType(HSSFCell.CELL_TYPE_STRING);        //将类型 改为 字符串 类型
                                cellValue = cell.toString();
                                break;
                            case HSSFCell.CELL_TYPE_ERROR:      //数据类型错误
                                break;
                        }
                        if (cellNUm == 0) {
                            //判断采集卡ID是否重复，判断id是否合法
                            if (ServerController.serverController.countRoom(new QueryWrapper<RoomBean>().eq("room_id", cellValue)) > 0 || !ManageController.judeId(cellValue)) {        //RoomID重复 停止解析此项数据
                                roomBean = null;
                                error.add(cellValue);
                                break;
                            }
                            roomBean.setRoomId(cellValue);
                        } else {
                            //判断采集器名称是否重复
                            long roomSize = ServerController.serverController.countRoom(new QueryWrapper<RoomBean>().eq("room_name", cellValue));
                            if (roomSize > 0) {        //RoomName重复 停止解析此项数据
                                error.add(cellValue);
                                roomBean = null;
                                break;
                            }
                            roomBean.setRoomName(cellValue);
                            roomBean.setCreateTime(new Date());
                            roomBean.setShowState(0);
                            roomBean.setState(1);
                        }
                    }
                }
                //存放一行的数据 不等null存放
                if (roomBean != null) {
                    listAll.add(roomBean);
                }

            }
        }
        is.close();
        return all;
    }
}

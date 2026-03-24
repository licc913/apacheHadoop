import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class RangerPoliciesExcelWriter {

    public static void main(String[] args) {
        try {
            // 加载Ranger_Policies.json文件
            File file = new File("Ranger_Policies.json");
            FileInputStream inputStream = new FileInputStream(file);
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(inputStream);

            // 创建Excel工作簿和工作表
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Policy Data");
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Name");
            headerRow.createCell(1).setCellValue("Accesses");
            headerRow.createCell(2).setCellValue("Users");
            headerRow.createCell(3).setCellValue("Groups");
            headerRow.createCell(4).setCellValue("Roles");
            headerRow.createCell(5).setCellValue("Tables");
            headerRow.createCell(6).setCellValue("Databases");

            JsonNode policiesNode = root.get("policies");
            int rowNum = 1;
            for (JsonNode policyNode : policiesNode) {
                String name = policyNode.get("name").asText();
                JsonNode policyItemsNode = policyNode.get("policyItems");
                for (JsonNode policyItem : policyItemsNode) {
                    JsonNode accessesNode = policyItem.get("accesses");
                    JsonNode usersNode = policyItem.get("users");
                    JsonNode groupsNode = policyItem.get("groups");
                    JsonNode rolesNode = policyItem.get("roles");

                    String accesses = "";
                    if (accessesNode != null && accessesNode.isArray()) {
                        StringBuilder accessesBuilder = new StringBuilder();
                        for (JsonNode access : accessesNode) {
                            accessesBuilder.append(access.get("type").asText()).append(", ");
                        }
                        accesses = accessesBuilder.toString();
                        accesses = accesses.substring(0, accesses.length() - 2); // Remove trailing comma and space
                    }

                    String users = "";
                    if (usersNode != null && usersNode.isArray()) {
                        StringBuilder usersBuilder = new StringBuilder();
                        for (JsonNode user : usersNode) {
                            usersBuilder.append(user.asText()).append(", ");
                        }
                        users = usersBuilder.toString();
                        users = users.substring(0, users.length() - 2); // Remove trailing comma and space
                    }

                    String groups = "";
                    if (groupsNode != null && groupsNode.isArray()) {
                        StringBuilder groupsBuilder = new StringBuilder();
                        for (JsonNode group : groupsNode) {
                            groupsBuilder.append(group.asText()).append(", ");
                        }
                        groups = groupsBuilder.toString();
                        groups = groups.substring(0, groups.length() - 2); // Remove trailing comma and space
                    }

                    String roles = "";
                    if (rolesNode != null && rolesNode.isArray()) {
                        StringBuilder rolesBuilder = new StringBuilder();
                        for (JsonNode role : rolesNode) {
                            rolesBuilder.append(role.asText()).append(", ");
                        }
                        roles = rolesBuilder.toString();
                        roles = roles.substring(0, roles.length() - 2); // Remove trailing comma and space
                    }

                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(name);
                    row.createCell(1).setCellValue(accesses);
                    row.createCell(2).setCellValue(users);
                    row.createCell(3).setCellValue(groups);
                    row.createCell(4).setCellValue(roles);

                    JsonNode resourcesNode = policyNode.get("resources");
                    if (resourcesNode != null) {
                        JsonNode tableNode = resourcesNode.get("table");
                        if (tableNode != null && tableNode.has("values")) {
                            String tables = tableNode.get("values").toString();
                            row.createCell(5).setCellValue(tables);
                        } else {
                            row.createCell(5).setCellValue("N/A");
                        }

                        JsonNode databaseNode = resourcesNode.get("database");
                        if (databaseNode != null && databaseNode.has("values")) {
                            String databases = databaseNode.get("values").toString();
                            row.createCell(6).setCellValue(databases);
                        } else {
                            row.createCell(6).setCellValue("N/A");
                        }
                    }
                }
            }

            // Write the workbook content to a file
            FileOutputStream fileOut = new FileOutputStream("PolicyData.xlsx");
            workbook.write(fileOut);
            fileOut.close();
            workbook.close();

            System.out.println("Excel file created successfully!");
        }
    }
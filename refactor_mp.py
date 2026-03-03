import os
import re

ENTITIES = [
    "UmsShop",
    "UmsMerchantApply",
    "UmsShopLog",
    "OmsOrderSplit",
    "OmsShippingTemplate",
    "OmsOrderReturnLog",
    "PmsProductReview",
    "UmsShopReview",
    "PmsProductReviewLike",
    "SmsGroupActivity",
    "SmsFullReduce",
    "UmsShopSettlementAccount",
    "OmsOrderSettlement",
    "UmsShopAccountFlow",
    "UmsShopSettlementSummary",
    "PmsProductFavorite",
    "UmsShopBanner",
    "UmsShopMessage",
]

BASE_DIR = "mall-admin/src/main/java/com/macro/mall"


def camel_to_snake(name):
    s1 = re.sub("(.)([A-Z][a-z]+)", r"\1_\2", name)
    return re.sub("([a-z0-9])([A-Z])", r"\1_\2", s1).lower()


def refactor_model(entity):
    path = os.path.join(BASE_DIR, f"model/{entity}.java")
    if not os.path.exists(path):
        return
    with open(path, "r") as f:
        content = f.read()

    if "com.baomidou.mybatisplus.annotation" in content:
        return

    # Add imports
    content = content.replace(
        "import lombok.Data;",
        "import lombok.Data;\nimport com.baomidou.mybatisplus.annotation.*;",
    )

    # Add TableName
    snake_case = camel_to_snake(entity)
    content = content.replace(
        f"public class {entity}", f'@TableName("{snake_case}")\npublic class {entity}'
    )

    # Add TableId
    content = content.replace(
        "private Long id;",
        '@TableId(value = "id", type = IdType.AUTO)\n    private Long id;',
    )

    with open(path, "w") as f:
        f.write(content)


def refactor_mapper(entity):
    path = os.path.join(BASE_DIR, f"mapper/{entity}Mapper.java")
    if not os.path.exists(path):
        return

    content = f"""package com.macro.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.macro.mall.model.{entity};

public interface {entity}Mapper extends BaseMapper<{entity}> {{
}}
"""
    with open(path, "w") as f:
        f.write(content)


def refactor_service(entity):
    path = os.path.join(BASE_DIR, f"service/{entity}Service.java")
    if not os.path.exists(path):
        return
    with open(path, "r") as f:
        content = f.read()

    if "com.baomidou.mybatisplus.extension.service.IService" in content:
        return

    content = content.replace(
        "import java.util.List;",
        "import java.util.List;\nimport com.baomidou.mybatisplus.extension.service.IService;",
    )
    content = content.replace(
        f"public interface {entity}Service {{",
        f"public interface {entity}Service extends IService<{entity}> {{",
    )

    with open(path, "w") as f:
        f.write(content)


def refactor_service_impl(entity):
    path = os.path.join(BASE_DIR, f"service/impl/{entity}ServiceImpl.java")
    if not os.path.exists(path):
        return
    with open(path, "r") as f:
        content = f.read()

    if "com.baomidou.mybatisplus.extension.service.impl.ServiceImpl" in content:
        return

    content = content.replace(
        "import org.springframework.stereotype.Service;",
        "import org.springframework.stereotype.Service;\nimport com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;\nimport com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;",
    )

    content = content.replace(
        f"public class {entity}ServiceImpl implements {entity}Service",
        f"public class {entity}ServiceImpl extends ServiceImpl<{entity}Mapper, {entity}> implements {entity}Service",
    )

    # Simple replaces for typical MBG mapper calls
    # Find the mapper variable name
    mapper_var = entity[0].lower() + entity[1:] + "Mapper"

    content = re.sub(
        r"@Autowired\s+private\s+" + entity + r"Mapper\s+[a-zA-Z0-9_]+;", "", content
    )

    # Replace method calls using regex to catch the dynamic variable name
    content = re.sub(r"[a-zA-Z0-9_]+\.insert\(", "this.save(", content)
    content = re.sub(
        r"[a-zA-Z0-9_]+\.updateByPrimaryKey\(", "this.updateById(", content
    )
    content = re.sub(r"[a-zA-Z0-9_]+\.selectByPrimaryKey\(", "this.getById(", content)
    content = re.sub(
        r"[a-zA-Z0-9_]+\.deleteByPrimaryKey\(", "this.removeById(", content
    )

    with open(path, "w") as f:
        f.write(content)


for entity in ENTITIES:
    refactor_model(entity)
    refactor_mapper(entity)
    refactor_service(entity)
    refactor_service_impl(entity)

print("Refactoring script executed.")

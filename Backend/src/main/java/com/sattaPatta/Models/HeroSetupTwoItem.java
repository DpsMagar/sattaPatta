package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.HeroSetupTwoItemResponse;
import jakarta.persistence.Column;
import jakarta.persistence.ColumnResult;
import jakarta.persistence.ConstructorResult;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedNativeQuery;
import jakarta.persistence.SqlResultSetMapping;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@SqlResultSetMapping(
        name = "HeroSetupTwoItemMapping",
        classes = @ConstructorResult(
                targetClass = HeroSetupTwoItemResponse.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "displayOrder", type = Integer.class),
                        @ColumnResult(name = "header", type = String.class),
                        @ColumnResult(name = "subHeader", type = String.class),
                        @ColumnResult(name = "image", type = String.class)
                }
        )
)
@NamedNativeQuery(
        name = "HeroSetupTwoItem.loadAll",
        resultSetMapping = "HeroSetupTwoItemMapping",
        query = """
            SELECT
                hs2.id AS id,
                hs2.display_order AS displayOrder,
                hs2.header AS header,
                hs2.sub_header AS subHeader,
                CASE
                    WHEN hs2.image IS NULL OR hs2.image = '' THEN
                        CASE hs2.display_order
                            WHEN 1 THEN '/images/banner-01.jpg'
                            WHEN 2 THEN '/images/banner-02.jpg'
                            ELSE '/images/banner-03.jpg'
                        END
                    WHEN hs2.image LIKE '/images/%' OR hs2.image LIKE 'http%' THEN hs2.image
                    ELSE CONCAT('/images/uploads/', hs2.image)
                END AS image
            FROM hero_setup_two_item hs2
            ORDER BY hs2.display_order ASC, hs2.id ASC
        """
)
@Entity
@Table(name = "hero_setup_two_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HeroSetupTwoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer displayOrder;

    @Column(nullable = false, length = 150)
    private String header;

    @Column(nullable = false, length = 150)
    private String subHeader;

    @Column(length = 255)
    private String image;
}

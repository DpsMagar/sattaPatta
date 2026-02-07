package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.UserListing;
import com.sattaPatta.Enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@SqlResultSetMapping(
        name = "AdminUsersListingMapping",
        classes = @ConstructorResult(
                targetClass = UserListing.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "name", type = String.class),
                        @ColumnResult(name = "email", type = String.class),
                        @ColumnResult(name = "role", type = String.class),
                        @ColumnResult(name = "status", type = Boolean.class),
                        @ColumnResult(name = "tokens", type = Integer.class),
                        @ColumnResult(name = "registeredAt", type = LocalDateTime.class)
                }
        )
)

@NamedNativeQuery(
        name="AdminUsersListing",
        resultSetMapping = "AdminUsersListingMapping",
        query = """
                SELECT
                    u.id            AS id,
                    u.username      AS name,
                    u.email         AS email,
                    u.role          AS role,
                    u.enabled       AS status,
                    tw.balance      AS tokens,
                    u.created_at    AS registeredAt
                FROM users u
                LEFT JOIN token_wallets tw ON tw.user_id = u.id
                ORDER BY u.created_at DESC;
"""
)


@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private StoreSeller storeId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private Boolean enabled = true;

    @OneToMany(mappedBy = "buyer")
    List<Transaction> transactions;
}



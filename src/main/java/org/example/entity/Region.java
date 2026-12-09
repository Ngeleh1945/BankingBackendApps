package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "region")
public class Region {
  @Id
  @Column(name = "regioncode")
  private String regionCode;
  private String country;
  private String state;
  private String city;
  private String district;
  @Column(name = "subdistrict")
  private String subDistrict;
}

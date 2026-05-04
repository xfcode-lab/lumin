package com.xfcode.infrastructure.oss;

import com.xfcode.infrastructure.oss.support.AliSmsProperties;
import com.xfcode.infrastructure.oss.support.DySmsProperties;
import com.xfcode.infrastructure.oss.support.TencentSmsProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmsProperties {
  private SmsType type;
  private AliSmsProperties aliSmsProperties;
  private DySmsProperties dySmsProperties;
  private TencentSmsProperties tencentSmsProperties;

  public SmsProperties(AliSmsProperties aliSmsProperties) {
    this.type = SmsType.ALI;
    this.aliSmsProperties = aliSmsProperties;
  }

  public SmsProperties(DySmsProperties dySmsProperties) {
    this.type = SmsType.SMS_CN;
    this.dySmsProperties = dySmsProperties;
  }
}

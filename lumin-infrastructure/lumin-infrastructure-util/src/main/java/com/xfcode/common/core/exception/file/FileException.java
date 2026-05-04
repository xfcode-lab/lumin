package com.xfcode.common.core.exception.file;


import com.xfcode.common.core.exception.BaseRuntimeException;

/**
 * 文件信息异常类
 * 
 * @author ruoyi
 */
public class FileException extends BaseRuntimeException
{
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args)
    {
        super("file", code, args, null);
    }

}

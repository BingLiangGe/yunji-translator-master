package com.yunjivip.cloud.api.util;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.OcrEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.starter.provider.youdao.model.OcrLineVo;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.Word;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author snh
 * @description: TODO Tesseract OCR 工具类
 * @date 2022/1/5
 */
public class TesseractUtils {


    /**
     * ocr v1 文字识别，不附带任何信息
     * @param file
     * @param langCode
     * @return
     * @throws IOException
     * @throws TesseractException
     */
    public static String ocrV1(File file, String langCode) throws IOException, TesseractException {
        BufferedImage bufferedImage=null;
        bufferedImage= ImageIO.read(file);
        if(bufferedImage!=null){
            bufferedImage=zoomInImage(bufferedImage);
        }
        Tesseract tesseract=new Tesseract();
        //如果环境变量中没有设置 TESSDATA_PREFIX 时需要指定训练的数据文件位置。
//        tesseract.setDatapath("");
        tesseract.setLanguage(langCode);
        return tesseract.doOCR(bufferedImage);
    }


    /**
     * 各个版本的OCR支持
     * @param file         识别的图片
     * @param langCode     语言代码
     * @param ocr          识别的版本 {@link OcrEnum}
     * @return
     * @throws IOException
     * @throws TesseractException
     */
    public static List<OcrLineVo> ocr(File file, String langCode, OcrEnum ocr) throws IOException, TesseractException {
        BufferedImage bufferedImage = ImageIO.read(file);
//        if(bufferedImage!=null){
////            bufferedImage=zoomInImage(bufferedImage);
////            bufferedImage=toGray(bufferedImage);
////            bufferedImage=binarize(bufferedImage);
//        }
        Tesseract tesseract=new Tesseract();
        //只进行 Tesseract
        tesseract.setOcrEngineMode(ITessAPI.TessOcrEngineMode.OEM_DEFAULT);
        tesseract.setPageSegMode(ITessAPI.TessPageSegMode.PSM_AUTO_OSD);
        tesseract.setLanguage(langCode);
        List<Word> list=null;
        String text="";
        switch (ocr){
            case TEXT_LINE:
                list=tesseract.getWords(bufferedImage, ITessAPI.TessPageIteratorLevel.RIL_TEXTLINE);
                break;
            case WORD:
                list=tesseract.getWords(bufferedImage, ITessAPI.TessPageIteratorLevel.RIL_WORD);
                break;
            case NONE:
                text=tesseract.doOCR(bufferedImage);
                break;
            default:
                throw new BusinessException(ResponseStatus.OCR_FAIL_MODEL);
        }
        List<OcrLineVo> ocrLineVos=new ArrayList<>();
        if(list!=null){
            for (Word word : list) {
                if(StringUtils.isBlank(word.getText())){
                    continue;
                }
                OcrLineVo vo=new OcrLineVo();
                vo.setText(word.getText());
                vo.setBoundingBox(JSONObject.toJSONString(word.getBoundingBox()));
                ocrLineVos.add(vo);
            };
        }
        if(StringUtils.isNotEmpty(text)){
            OcrLineVo vo=new OcrLineVo();
            vo.setText(text);
            ocrLineVos.add(vo);
        }
        return ocrLineVos;
    }

    /**
     * 图片放大2倍，这样识别的精确度更高
     *
     * @param originBufImage
     * @return
     */
    public static BufferedImage zoomInImage(BufferedImage originBufImage) {
        int width = originBufImage.getWidth() * 2;
        int height = originBufImage.getHeight() * 2;
        BufferedImage newImage = new BufferedImage(width, height, originBufImage.getType());
        Graphics g = newImage.getGraphics();
        g.drawImage(originBufImage, 0, 0, width, height, null);
        g.dispose();
        return newImage;
    }


    /**
     * 图片高亮度
     * @param original
     * @return
     */
    public static BufferedImage toGray(BufferedImage original) {
        int alpha, red, green, blue;
        int newPixel;
        BufferedImage lum = new BufferedImage(original.getWidth(), original.getHeight(), original.getType());
        for (int i = 0; i < original.getWidth(); i++) {
            for (int j = 0; j < original.getHeight(); j++) {
                alpha = new Color(original.getRGB(i, j)).getAlpha();
                red = new Color(original.getRGB(i, j)).getRed();
                green = new Color(original.getRGB(i, j)).getGreen();
                blue = new Color(original.getRGB(i, j)).getBlue();

                red = (int) (0.21 * red + 0.71 * green + 0.07 * blue);
                newPixel = colorToRGB(alpha, red, green, blue);
                lum.setRGB(i, j, newPixel);
            }
        }
        return lum;
    }

    /**
     * 图片二值化
     * @param original
     * @return
     */
    public static BufferedImage binarize(BufferedImage original){
        int red,newPixel;
        int threshold=otsuTreshold(original);
        BufferedImage binarized = new BufferedImage(original.getWidth(), original.getHeight(), original.getType());
        for(int i=0; i<original.getWidth(); i++) {
            for(int j=0; j<original.getHeight(); j++) {

                // Get pixels
                red = new Color(original.getRGB(i, j)).getRed();
                int alpha = new Color(original.getRGB(i, j)).getAlpha();
                if(red > threshold) {
                    newPixel = 255;
                }
                else {
                    newPixel = 0;
                }
                newPixel = colorToRGB(alpha, newPixel, newPixel, newPixel);
                binarized.setRGB(i, j, newPixel);

            }
        }
        return binarized;
    }

    /**
     * 图片噪音消除
     * @param Image
     */
    public static void noiseremove(BufferedImage Image)
    {
        int Height=Image.getHeight();
        int Width=Image.getWidth();
        for(int i=0; i<Height; i++)
        {
            for(int j=0; j<Width; j++)
            {
                int red=new Color(Image.getRGB(j,i)).getRed();
                int T=0;
                if(j-1>=0)
                {
                    if(red!=(new Color(Image.getRGB(j-1,i)).getRed()))
                        T++;
                }
                else
                    T++;
                if(i-1>=0)
                {
                    if(red!=(new Color(Image.getRGB(j,i-1)).getRed()))
                        T++;
                }
                else
                    T++;
                if(j+1<Width)
                {
                    if(red!=(new Color(Image.getRGB(j+1,i)).getRed()))
                        T++;
                }
                else
                    T++;
                if(i+1<Height)
                {
                    if(red!=(new Color(Image.getRGB(j,i+1)).getRed()))
                        T++;
                }
                else
                    T++;

                if(T==4)
                {
                    int newPixel=new Color(Image.getRGB(j,i+1)).getRed();
                    int alpha=new Color(Image.getRGB(j,i+1)).getAlpha();
                    newPixel = colorToRGB(alpha, newPixel, newPixel, newPixel);
                    Image.setRGB(j,i, newPixel);

                }
            }
        }

    }

    /**
     * 获取二元阈值
     * @param original
     * @return
     */
    public static int otsuTreshold(BufferedImage original){
        int[] histogram = imageHistogram(original);
        int total = original.getHeight() * original.getWidth();

        float sum = 0;
        for(int i=0; i<256; i++) sum += i * histogram[i];

        float sumB = 0;
        int wB = 0;
        int wF = 0;

        float varMax = 0;
        int threshold = 0;

        for(int i=0 ; i<256 ; i++) {
            wB += histogram[i];
            if(wB == 0) continue;
            wF = total - wB;

            if(wF == 0) break;

            sumB += (float) (i * histogram[i]);
            float mB = sumB / wB;
            float mF = (sum - sumB) / wF;

            float varBetween = (float) wB * (float) wF * (mB - mF) * (mB - mF);

            if(varBetween > varMax) {
                varMax = varBetween;
                threshold = i;
            }
        }
        return threshold;
    }

    public static int[] imageHistogram(BufferedImage input){
        int[] histogram = new int[256];

        for(int i=0; i<histogram.length; i++) histogram[i] = 0;

        for(int i=0; i<input.getWidth(); i++) {
            for(int j=0; j<input.getHeight(); j++) {
                int red = new Color(input.getRGB (i, j)).getRed();
                histogram[red]++;
            }
        }

        return histogram;
    }

    public static int colorToRGB(int alpha, int red, int green, int blue) {
        int newPixel = 0;
        newPixel += alpha;
        newPixel = newPixel << 8;
        newPixel += red;
        newPixel = newPixel << 8;
        newPixel += green;
        newPixel = newPixel << 8;
        newPixel += blue;
        return newPixel;
    }

    public static void main(String[] args) throws TesseractException, IOException {
        File file = new File("D:/uig.png");
        System.out.println(ocr(file, "uig", OcrEnum.TEXT_LINE));
    }
}

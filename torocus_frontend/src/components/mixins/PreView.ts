import { Component, Vue } from 'vue-property-decorator';
import { parseFileUrl, parseImageUrl } from '@/utils/Filter';

@Component
export default class PreView extends Vue {
  /* 文件预览/下载 */
  preView(url: string, download: boolean) {
    const fileUrl = parseFileUrl(url);
    const link = document.createElement('a');
    link.style.display = 'none';
    if (download) {
      link.href = `${fileUrl}&download=true`;
    } else {
      link.target = '_blank';
      link.href = `${fileUrl}`;
    }
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link); // 下载完成移除元素
  }
  /*图片预览 */
  imgView(url: string) {
    const fileUrl = parseImageUrl(url);
    const link = document.createElement('a');
    link.style.display = 'none';

    link.target = '_blank';
    link.href = `${fileUrl}`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link); // 下载完成移除元素
  }
}

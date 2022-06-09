#!/usr/bin/env bash
# 覆盖率相关内容
echo "coverage prepare"
sudo -iu sankuai

function rm_merge_class() {
    if [ -d /opt/meituan/mobile/mergeclasses ]; then
      echo "coverage: remove mergeclasses";
      rm -rf /opt/meituan/mobile/mergeclasses
    fi
}

function auto_add_pub_key() {
    authorized_keys_path="/home/sankuai/.ssh/authorized_keys"

    # 注意注意注意：$PROFILE 换成自己项目中用来判断环境的变量名
    if [ "$PROFILE" == "staging" ] || [ "$PROFILE" == "qatest" ]; then
        if [ -f $authorized_keys_path ]; then
          coverageserver_test01_pub_key="ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCtY0uo9jIxa5xWaADPsG3MKg1yZadLQ9YQ0pacKZtGIGymFfN/3AaBe6R5t1nLM46cIn4x9VqE1YJQ2RVxrTG/9h4xKr+idq3SEHvkdORK9b9qmRGe/LeTIgxZuh0ZqmBtwGmX/iY4rO+HjEGrgCjPfWMBjtqBsDQ4aldJi+nu0MrczVmGMpKMoQPO9wRL8dweaPdMLhxZrRiTk++rNZnngretNIIaKDs/Hkznwz1+ThLMP0Er7HSr27atSydbkhDp76pf+c++ycxVL6c1U/rbXtc/scUHeQ71i1G8Rw6B/wTDpO2fWJo22bX46Y+L51qtPdoTMzV7WsP3PDv2DFET sankuai@set-gh-movie-qa-coverageserver-test02.mt"
          coverageserver_prod01_pub_key="ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCqf/gE5xJGrhqsti1TTODRJTCffqR6LBIzXfp4vCPnkNcg3l2qCY31LV+UB4enF2dJ5nNsqoRvzGDZmrVu1L6y1nUamp4/1rTCQ3tmswDxlzhxl+0nx1kcLiWlpO2XMF7jWotN/7YBH9nB5SShcvU/cuE/xMpAakAIEw8csjr4UfLznAbQTv9VY5V4IpuRN7cWm2jVaFTP2iK1xgU6gnXpSy87iUuerX8V4qLJB0D3YwM0kKlxdAjcLlf2vV+hwApx/QAkTnz4CIwVcF8h2nGiS5nbj5CWlpg4QdOJKqFyum+VHkcnWGvVjF+JEB0FL7GRgWs6fjYwp7tECeHdqqch sankuai@set-tx-movie-qa-coverageserver02.mt"

          if [ -z "`grep "$coverageserver_test01_pub_key" $authorized_keys_path`" ]; then
            echo "coverage: add coverageserver_test01_pub_key"
            echo "$coverageserver_test01_pub_key" >> $authorized_keys_path
          fi
          if [ -z "`grep "$coverageserver_prod01_pub_key" $authorized_keys_path`" ]; then
            echo "coverage: add coverageserver_prod01_pub_key"
            echo "$coverageserver_prod01_pub_key" >> $authorized_keys_path
          fi
        fi
    else
      echo "coverage: only adding public keys in staging environment or test environment is supported"
      exit 1
    fi
}

rm_merge_class
auto_add_pub_key
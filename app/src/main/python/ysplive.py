from __future__ import annotations 
import argparse 
import atexit 
import base64 
import binascii 
import collections 
import contextlib 
import dataclasses 
import datetime 
import gzip 
import hashlib 
import hmac as _hmac 
import http .client 
import http .cookiejar 
from http .server import BaseHTTPRequestHandler ,ThreadingHTTPServer 
import json 
import math 
import os 
import random 
import re 
import secrets 
import select 
import shutil 
import signal 
import socket 
import ssl 
import subprocess 
import struct 
import sys 
import threading 
import time 
import urllib .error 
import urllib .parse 
import urllib .request 
import uuid 
from collections import deque 
urllib .request .install_opener (urllib .request .build_opener (urllib .request .ProxyHandler ({}))) 
__version__ = '20261124'
AUTHOR_COMMUNITY ='https://t.me/garysclub'
AUTHOR_CHANNEL ='https://t.me/garysclubchannel'
AUTHOR_NOTICE =f'''📢 首发地址
社区：Gary's Club ({AUTHOR_COMMUNITY})
频道：Gary's Club Channel ({AUTHOR_CHANNEL})
⚠️ 其他任何分发渠道均非作者本人！'''
AK ='9f5c54c4ed0e50109b800f7e28fec205'
RSA_PUBLIC_KEY_B64 ='MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAkKeLy4ywWLSnBkwRyqYgF3HMIj05V5uuh5HjyEsZOWnu1NHu3jPQv3sr32wwQNYv5qapsNXmNgLUDHtgHZxqPQAYXltjSRc0qhcD286t62wOIHId8zXS3s1Jy4rgU4qjQWzI9rp/1sE0pMsmwTaJa4zuJ5iz8VwF8Av5oJ1k+HxY+/HLnjNlW1hmWLpuDYmkZYuAoTHa1VGeHQh9FEKI8ZcL3GTQphShUoC+Kg3P1hGUVTtCYapmzPS5lkAdwebuzwvTCfGiTErYZCnPBUSeV7BVlgjtLYIi29KvF0a8FHsJMfe/UdHcyW/RihsIYOtDQcRRpFGXyPXbVrzFJse24QIDAQAB'
CLOUD_GET_URL ='https://ytpcloudws.cctv.cn/cloudps/wssapi/device/v2/get'
CLOUD_REGISTER_URL ='https://ytpcloudws.cctv.cn/cloudps/wssapi/device/v2/register'
APP_START_URL ='https://ytpaddr.cctv.cn/gsnw/api/app/start/v1/01'
DRM_CONFIG_URL ='https://ytpaddr.cctv.cn/gsnw/drm/config/obtain/v1'
VERSION_CONFIG_URL ='https://ytpaddr.cctv.cn/gsnw/version/config/obtain/v1'
DICTIONARY_URL ='https://ytpaddr.cctv.cn/gsnw/player/dictionary/obtain/v1'
INDEX_URL ='https://ytpaddr.cctv.cn/gsnw/api/index/v1/01'
REPORT_SINGLE_URL ='https://ytpdata.cctv.cn/das/app/data/message/single'
COLLECT_REPORT_URL ='https://collect.cctv.cn/cctvmobileinf/rest/cctv/receive/new/app'
LIVE_V1_01_URL ='https://ytpaddr.cctv.cn/gsnw/api/live/v1/01'
LIVE_V1_02_URL ='https://ytpaddr.cctv.cn/gsnw/api/live/v1/02'
VDN_GETSTREAM_URL ='https://ytpvdn.cctv.cn/cctvmobileinf/rest/cctv/videoliveUrl/getstream'
DEFAULT_LIVE_USER_ID ='BAEBFF2B-C516-4F34-ABC0-A824A6461CBD'
DEFAULT_DEVICE_NAME ='央视频电视投屏助手'
VDN_APP_NAME ='央视频电视投屏助手'
REPORT_APP_KEY ='1178c84d-4818-44ff-b415-02106e87e144'
COLLECT_SDK_VERSION ='1.0.0'
DEFAULT_PAGE_NAME ='com.cctv.tv.mvp.ui.activity.MainActivity'
DEFAULT_ACCEPT_LANGUAGE ='zh-CN,zh;q=0.8'
RESULT_OK =0 
RESULT_NEEDS_REGISTER =601 
RESULT_GET_MISSING_OR_INVALID =2 
RESULT_REGISTERED_ELSEWHERE =694 
RESULT_REGISTER_RETRY_LATER =695 
_SBOX =(99 ,124 ,119 ,123 ,242 ,107 ,111 ,197 ,48 ,1 ,103 ,43 ,254 ,215 ,171 ,118 ,202 ,130 ,201 ,125 ,250 ,89 ,71 ,240 ,173 ,212 ,162 ,175 ,156 ,164 ,114 ,192 ,183 ,253 ,147 ,38 ,54 ,63 ,247 ,204 ,52 ,165 ,229 ,241 ,113 ,216 ,49 ,21 ,4 ,199 ,35 ,195 ,24 ,150 ,5 ,154 ,7 ,18 ,128 ,226 ,235 ,39 ,178 ,117 ,9 ,131 ,44 ,26 ,27 ,110 ,90 ,160 ,82 ,59 ,214 ,179 ,41 ,227 ,47 ,132 ,83 ,209 ,0 ,237 ,32 ,252 ,177 ,91 ,106 ,203 ,190 ,57 ,74 ,76 ,88 ,207 ,208 ,239 ,170 ,251 ,67 ,77 ,51 ,133 ,69 ,249 ,2 ,127 ,80 ,60 ,159 ,168 ,81 ,163 ,64 ,143 ,146 ,157 ,56 ,245 ,188 ,182 ,218 ,33 ,16 ,255 ,243 ,210 ,205 ,12 ,19 ,236 ,95 ,151 ,68 ,23 ,196 ,167 ,126 ,61 ,100 ,93 ,25 ,115 ,96 ,129 ,79 ,220 ,34 ,42 ,144 ,136 ,70 ,238 ,184 ,20 ,222 ,94 ,11 ,219 ,224 ,50 ,58 ,10 ,73 ,6 ,36 ,92 ,194 ,211 ,172 ,98 ,145 ,149 ,228 ,121 ,231 ,200 ,55 ,109 ,141 ,213 ,78 ,169 ,108 ,86 ,244 ,234 ,101 ,122 ,174 ,8 ,186 ,120 ,37 ,46 ,28 ,166 ,180 ,198 ,232 ,221 ,116 ,31 ,75 ,189 ,139 ,138 ,112 ,62 ,181 ,102 ,72 ,3 ,246 ,14 ,97 ,53 ,87 ,185 ,134 ,193 ,29 ,158 ,225 ,248 ,152 ,17 ,105 ,217 ,142 ,148 ,155 ,30 ,135 ,233 ,206 ,85 ,40 ,223 ,140 ,161 ,137 ,13 ,191 ,230 ,66 ,104 ,65 ,153 ,45 ,15 ,176 ,84 ,187 ,22 )
_RCON =(1 ,2 ,4 ,8 ,16 ,32 ,64 ,128 ,27 ,54 )
def _xtime (a :int )->int :
    return (a <<1 ^283 )&255 if a &128 else a <<1 &255 
def _aes256_key_schedule (key :bytes ):
    assert len (key )==32 
    w =[int .from_bytes (key [i :i +4 ],'big')for i in range (0 ,32 ,4 )]
    for i in range (8 ,60 ):
        temp =w [i -1 ]
        if i %8 ==0 :
            temp =_SBOX [temp >>16 &255 ]<<24 |_SBOX [temp >>8 &255 ]<<16 |_SBOX [temp &255 ]<<8 |_SBOX [temp >>24 &255 ]
            temp ^=_RCON [i //8 -1 ]<<24 
        elif i %8 ==4 :
            temp =_SBOX [temp >>24 &255 ]<<24 |_SBOX [temp >>16 &255 ]<<16 |_SBOX [temp >>8 &255 ]<<8 |_SBOX [temp &255 ]
        w .append (w [i -8 ]^temp )
    return [b''.join ((word .to_bytes (4 ,'big')for word in w [i :i +4 ]))for i in range (0 ,60 ,4 )]
def _add_round_key (state ,rk :bytes ):
    for i in range (16 ):
        state [i ]^=rk [i ]
def _sub_bytes (state ):
    for i in range (16 ):
        state [i ]=_SBOX [state [i ]]
def _shift_rows (s ):
    s [1 ],s [5 ],s [9 ],s [13 ]=(s [5 ],s [9 ],s [13 ],s [1 ])
    s [2 ],s [6 ],s [10 ],s [14 ]=(s [10 ],s [14 ],s [2 ],s [6 ])
    s [3 ],s [7 ],s [11 ],s [15 ]=(s [15 ],s [3 ],s [7 ],s [11 ])
def _mix_columns (s ):
    for c in range (4 ):
        a0 ,a1 ,a2 ,a3 =(s [4 *c ],s [4 *c +1 ],s [4 *c +2 ],s [4 *c +3 ])
        s [4 *c ]=_xtime (a0 )^(_xtime (a1 )^a1 )^a2 ^a3 
        s [4 *c +1 ]=a0 ^_xtime (a1 )^(_xtime (a2 )^a2 )^a3 
        s [4 *c +2 ]=a0 ^a1 ^_xtime (a2 )^(_xtime (a3 )^a3 )
        s [4 *c +3 ]=_xtime (a0 )^a0 ^a1 ^a2 ^_xtime (a3 )
def _aes256_encrypt_block_rk (rk :list ,block :bytes )->bytes :
    s =bytearray (block )
    _add_round_key (s ,rk [0 ])
    for rnd in range (1 ,14 ):
        _sub_bytes (s )
        _shift_rows (s )
        _mix_columns (s )
        _add_round_key (s ,rk [rnd ])
    _sub_bytes (s )
    _shift_rows (s )
    _add_round_key (s ,rk [14 ])
    return bytes (s )
def aes256_encrypt_block (key :bytes ,block :bytes )->bytes :
    return _aes256_encrypt_block_rk (_aes256_key_schedule (key ),block )
def _gf_mult (x :int ,y :int )->int :
    r =299076299051606071403356588563077529600 
    z =0 
    v =y 
    for _ in range (128 ):
        if x &170141183460469231731687303715884105728 :
            z ^=v 
        if v &1 :
            v =v >>1 ^r 
        else :
            v >>=1 
        x =x <<1 &340282366920938463463374607431768211455 
    return z 
def _ghash (h :int ,aad :bytes ,ct :bytes )->int :
    x =0 
    def _blocks (data :bytes ):
        for i in range (0 ,len (data ),16 ):
            blk =data [i :i +16 ]
            if len (blk )<16 :
                blk =blk +b'\x00'*(16 -len (blk ))
            yield int .from_bytes (blk ,'big')
    for b in _blocks (aad ):
        x =_gf_mult (x ^b ,h )
    for b in _blocks (ct ):
        x =_gf_mult (x ^b ,h )
    lens =len (aad )*8 <<64 |len (ct )*8 
    x =_gf_mult (x ^lens ,h )
    return x 
def _inc32 (block :bytes )->bytes :
    ctr =int .from_bytes (block [12 :],'big')
    return block [:12 ]+(ctr +1 &4294967295 ).to_bytes (4 ,'big')
def _gctr_rk (rk :list ,icb :bytes ,data :bytes )->bytes :
    out =bytearray ()
    cb =icb 
    for i in range (0 ,len (data ),16 ):
        ks =_aes256_encrypt_block_rk (rk ,cb )
        chunk =data [i :i +16 ]
        out +=bytes ((a ^b for a ,b in zip (chunk ,ks )))
        cb =_inc32 (cb )
    return bytes (out )
def _gctr (key :bytes ,icb :bytes ,data :bytes )->bytes :
    return _gctr_rk (_aes256_key_schedule (key ),icb ,data )
def aes_gcm_encrypt (key :bytes ,nonce :bytes ,plaintext :bytes ,aad :bytes =b'')->bytes :
    assert len (key )==32 and len (nonce )==12 
    rk =_aes256_key_schedule (key )
    h =int .from_bytes (_aes256_encrypt_block_rk (rk ,b'\x00'*16 ),'big')
    j0 =nonce +b'\x00\x00\x00\x01'
    ct =_gctr_rk (rk ,_inc32 (j0 ),plaintext )
    s =_ghash (h ,aad ,ct ).to_bytes (16 ,'big')
    tag =bytes ((a ^b for a ,b in zip (_aes256_encrypt_block_rk (rk ,j0 ),s )))
    return ct +tag 
def aes_gcm_decrypt (key :bytes ,nonce :bytes ,ct_and_tag :bytes ,aad :bytes =b'')->bytes :
    if len (ct_and_tag )<16 :
        raise ValueError ('AES-GCM payload too short')
    ct ,tag =(ct_and_tag [:-16 ],ct_and_tag [-16 :])
    rk =_aes256_key_schedule (key )
    h =int .from_bytes (_aes256_encrypt_block_rk (rk ,b'\x00'*16 ),'big')
    j0 =nonce +b'\x00\x00\x00\x01'
    s =_ghash (h ,aad ,ct ).to_bytes (16 ,'big')
    expect =bytes ((a ^b for a ,b in zip (_aes256_encrypt_block_rk (rk ,j0 ),s )))
    if not _hmac .compare_digest (tag ,expect ):
        raise ValueError ('AES-GCM decrypt failed')
    return _gctr_rk (rk ,_inc32 (j0 ),ct )
def _mgf1_sha256 (seed :bytes ,length :int )->bytes :
    out =bytearray ()
    counter =0 
    while len (out )<length :
        out +=hashlib .sha256 (seed +counter .to_bytes (4 ,'big')).digest ()
        counter +=1 
    return bytes (out [:length ])
def _oaep_encode_sha256 (message :bytes ,k :int ,seed :bytes )->bytes :
    hlen =32 
    if len (message )>k -2 *hlen -2 :
        raise ValueError ('OAEP message too long')
    lhash =hashlib .sha256 (b'').digest ()
    ps =b'\x00'*(k -len (message )-2 *hlen -2 )
    db =lhash +ps +b'\x01'+message 
    db_mask =_mgf1_sha256 (seed ,k -hlen -1 )
    masked_db =bytes ((a ^b for a ,b in zip (db ,db_mask )))
    seed_mask =_mgf1_sha256 (masked_db ,hlen )
    masked_seed =bytes ((a ^b for a ,b in zip (seed ,seed_mask )))
    return b'\x00'+masked_seed +masked_db 
def _der_read_tlv (der :bytes ,pos :int ):
    assert der [pos ]==48 ,'expected SEQUENCE'
    pos +=1 
    ln ,pos =_der_read_len (der ,pos )
    end =pos +ln 
    items =[]
    while pos <end :
        tag =der [pos ]
        pos +=1 
        ln2 ,pos =_der_read_len (der ,pos )
        items .append ((tag ,der [pos :pos +ln2 ]))
        pos +=ln2 
    return items 
def _der_read_len (der :bytes ,pos :int ):
    first =der [pos ]
    pos +=1 
    if first &128 ==0 :
        return (first ,pos )
    n =first &127 
    return (int .from_bytes (der [pos :pos +n ],'big'),pos +n )
def _der_read_int (raw :bytes )->int :
    return int .from_bytes (raw ,'big')
def parse_spki_rsa_pubkey (der :bytes ):
    outer =_der_read_tlv (der ,0 )
    bitstring =outer [1 ][1 ]
    assert bitstring [0 ]==0 
    inner =_der_read_tlv (bitstring [1 :],0 )
    n =_der_read_int (inner [0 ][1 ])
    e =_der_read_int (inner [1 ][1 ])
    return (n ,e )
def rsa_oaep_sha256_encrypt (der :bytes ,message :bytes ,seed :bytes )->bytes :
    n ,e =parse_spki_rsa_pubkey (der )
    k =(n .bit_length ()+7 )//8 
    em =_oaep_encode_sha256 (message ,k ,seed )
    m =int .from_bytes (em ,'big')
    c =pow (m ,e ,n )
    return c .to_bytes (k ,'big')
class YsptpError (Exception ):
    pass 
def now_f64 ()->float :
    return time .time ()
def current_time_ms ()->int :
    return int (now_f64 ()*1000.0 )
def rust_round (x :float )->float :
    return math .floor (x +0.5 )
def sha1_upper (value :str )->str :
    return hashlib .sha1 (value .encode ('utf-8')).hexdigest ().upper ()
def sha256_hex (value :str )->str :
    return hashlib .sha256 (value .encode ('utf-8')).hexdigest ()
def md5_hex (value :str )->str :
    return hashlib .md5 (value .encode ('utf-8')).hexdigest ()
global_log_ring =collections .deque (maxlen =120 )
_log_lock =threading .Lock ()
_last_log_times ={}
def log (msg ,min_interval =0.0 ):
    now =time .time ()
    clean_msg =str (msg ).strip ()
    if not clean_msg :
        return 
    with _log_lock :
        interval =min_interval if min_interval >0.0 else 1.5 
        last_t =_last_log_times .get (clean_msg ,0.0 )
        if now -last_t <interval :
            return 
        _last_log_times [clean_msg ]=now 
        if len (_last_log_times )>600 :
            _last_log_times .clear ()
        line ='[%s] %s'%(time .strftime ('%H:%M:%S'),clean_msg )
        global_log_ring .append (line )
        _log_persist (line )
    print (line ,flush =True )

# 日志落盘：出问题时（尤其是"开机后卫视全挂"这类瞬时故障）事后能回查时间线，
# 不再依赖用户复述。文件在应用私有目录，只保留**一个** gwlog.txt：
# 超过 384KB 时在文件内部裁剪，只留最近约 96KB 重写回去，
# 不另开 gwlog.txt.1/.2，避免日志文件越攒越多占空间。
_LOG_FILE_PATH =['']
_LOG_FILE_LINES =[0]
def _log_rotate (path ):
    """文件内裁剪：保留尾部约 96KB 覆盖写回，始终只有一个日志文件。"""
    keep =96 *1024 
    with open (path ,'rb')as f :
        f .seek (0 ,2 )
        size =f .tell ()
        f .seek (max (0 ,size -keep ))
        tail =f .read ()
    # 丢掉被切断的半行（也从字节边界丢掉了半个多字节字符）
    nl =tail .find (b'\n')
    if nl >0 :
        tail =tail [nl +1 :]
    head =('[%s] [系统] 日志超过 384KB，已裁剪，仅保留最近约 %dKB\n'%(time .strftime ('%H:%M:%S'),keep //1024 )).encode ('utf-8')
    with open (path ,'wb')as f :
        f .write (head )
        f .write (tail )
def _log_persist (line ):
    path =_LOG_FILE_PATH [0 ]
    if not path :
        return 
    try :
        with open (path ,'a',encoding ='utf-8')as f :
            f .write (line +'\n')
        _LOG_FILE_LINES [0 ]+=1 
        if _LOG_FILE_LINES [0 ]%200 ==0 and os .path .getsize (path )>384 *1024 :
            try :
                _log_rotate (path )
            except OSError :
                pass 
    except Exception :
        _LOG_FILE_PATH [0 ]=''
def java_string_hashcode (value :str )->int :
    h =0 
    for ch in value :
        h =h *31 +ord (ch )&4294967295 
    return h -4294967296 if h &2147483648 else h 
def java_uuid_from_hashes (msb_hash :int ,lsb_hash :int )->str :
    msb =msb_hash &18446744073709551615 
    lsb =lsb_hash &18446744073709551615 
    return f'{msb <<64 |lsb :032x}'
def native_day0_ms (now_s :int )->int :
    return 86400000 *((now_s +28800 )//86400 )-28800000 
def compute_fingerprint (x_uid :str ,now_ms :int ):
    day0_ms =native_day0_ms (now_ms //1000 )
    first =sha256_hex (f'{AK }{x_uid }{now_ms }{day0_ms }')
    return (sha256_hex (first ),now_ms ,day0_ms )
def random_hex_string (length :int )->str :
    return ''.join ((secrets .choice ('0123456789abcdef')for _ in range (length )))
def random_mac_address ()->str :
    raw =bytearray (secrets .token_bytes (6 ))
    raw [0 ]=(raw [0 ]|2 )&254 
    return ':'.join ((f'{b :02x}'for b in raw ))
def sanitize_profile_id (value :str )->str :
    out =[]
    last_underscore =False 
    for ch in value :
        if ch .isascii ()and ch .isalnum ():
            out .append (ch .lower ())
            last_underscore =False 
        elif not last_underscore :
            out .append ('_')
            last_underscore =True 
    return ''.join (out ).strip ('_')
def resolution_from_screen_param (screen_param :str )->str :
    parts =screen_param .split ('-')
    if len (parts )>=2 and parts [0 ]and parts [1 ]:
        return f'{parts [0 ]}*{parts [1 ]}'
    return '3840*2160'
def channels ():
    return [('cctv1','Live1717729995180256'),('cctv2','Live1718261577870260'),('cctv3','Live1718261955077261'),('cctv4','Live1718276148119264'),('cctv5','Live1719474204987287'),('cctv5p','Live1719473996025286'),('cctv7','Live1718276412224269'),('cctv8','Live1718276458899270'),('cctv9','Live1718276503187272'),('cctv10','Live1718276550002273'),('cctv11','Live1718276603690275'),('cctv12','Live1718276623932276'),('cctv13','Live1718276575708274'),('cctv14','Live1718276498748271'),('cctv15','Live1718276319614267'),('cctv16','Live1718276256572265'),('cctv17','Live1718276138318263'),('cctv4k','Live1767871224782105'),('cctv8k','Live1688400593818102'),('cctv164k','Live1704966749996185'),('cgtn','Live1719392219423280'),('cgtnfr','Live1719392670442283'),('cgtnru','Live1719392779653284'),('cgtnar','Live1719392885692285'),('cgtnes','Live1719392560433282'),('cgtndoc','Live1719392360336281')]
def channel_by_name (name :str ):
    for c ,live_id in channels ():
        if c ==name :
            return live_id 
    return None 
def has_http_400 (lower :str )->bool :
    return 'http 400'in lower or 'status=400'in lower 
def is_session_core_http_400 (lower :str )->bool :
    return has_http_400 (lower )and any ((needle in lower for needle in ('app/start','live/v1/01','live/v1/02','vdn','heartbeat')))
def is_control_plane_http_400 (lower :str )->bool :
    return has_http_400 (lower )and any ((needle in lower for needle in ('app/start','dictionary','app event','page event','cloud_get','cloud get','cloud_register','cloud register','device info','heartbeat','index','drm config','version config','live/v1/01','live/v1/02','vdn','collect report')))
def is_session_invalidating_error (message :str )->bool :
    lower =message .lower ()
    return 'app/start'in lower or 'decrypt'in lower or 'session_key'in lower or ('missing encrypted session key'in lower )or is_session_core_http_400 (lower )or ('live/v1/01 http 400'in lower )or ('live/v1/01 http 401'in lower )or ('live/v1/01 http 403'in lower )or ('live/v1/02 http 400'in lower )or ('live/v1/02 http 401'in lower )or ('live/v1/02 http 403'in lower )or ('vdn http 400'in lower )or ('vdn http 401'in lower )or ('vdn http 403'in lower )or ('内部错误'in lower )or ('no usable url'in lower )or ('missing videos'in lower )
def is_identity_recoverable_error (message :str )->bool :
    lower =message .lower ()
    return is_session_invalidating_error (message )or is_control_plane_http_400 (lower )or 'upstream m3u8 http 400'in lower or ('upstream m3u8 http 401'in lower )or ('upstream m3u8 http 403'in lower )or ('upstream m3u8 http 404'in lower )or ('playlist response missing'in lower )or ('invalid playlist status'in lower )or ('connection reset'in lower )or ('connection refused'in lower )or ('operation timed out'in lower )or ('timed out'in lower )or ('network is unreachable'in lower )or ('nodename nor servname'in lower )or ('failed to lookup address'in lower )
def normalize_channel (raw :str )->str :
    key =raw .strip ().strip ('/').lower ()
    if key .endswith ('.m3u8'):
        key =key [:-len ('.m3u8')]
    if key in ('cctv16-4k','cctv16_4k','cctv16/4k','cctv16(4k)'):
        return 'cctv164k'
    return key 
TRUE_4K_CHANNELS ={'cctv4k','cctv8k','cctv164k'}
@dataclasses .dataclass 
class DeviceProfile :
    android_id :str =''
    mac :str =''
    hardware :str =''
    board :str =''
    brand :str =''
    device :str =''
    manufacturer :str =''
    model :str =''
    product :str =''
    tags :str =''
    build_type :str =''
    user :str =''
    resolution :str =''
    display :str =''
    version_id :str =''
    host :str =''
    fingerprint :str =''
    report_model :str =''
    @classmethod 
    def from_dict (cls ,d :dict )->'DeviceProfile':
        return cls (**{f .name :str (d .get (f .name ,''))for f in dataclasses .fields (cls )})
@dataclasses .dataclass 
class DeviceState :
    schema_version :int =1 
    profile_source :str =''
    profile :DeviceProfile =dataclasses .field (default_factory =DeviceProfile )
    screen_param :str =''
    cast_model :str =''
    x_uid :str =''
    cloud_guid :str =''
    registered_at :float =0.0 
    updated_at :float =0.0 
@dataclasses .dataclass 
class Identity :
    x_uid :str =''
    x_fingerprint :str =''
    fingerprint_timestamp_ms :int =0 
    headers :dict =dataclasses .field (default_factory =dict )
@dataclasses .dataclass 
class ChannelEntry :
    channel :str =''
    live_id :str =''
    final_url :str =''
    playback_headers :dict =dataclasses .field (default_factory =dict )
    android_id :str =''
    x_uid :str =''
    rate :str =''
    rate_name :str =''
    raw_live_host :str =''
    final_host :str =''
    refreshed_at :float =0.0 
    expires_at :float =0.0 
    generation :int =0 
    last_refresh_error :str =''
    last_refresh_failed_at :float =0.0 
    session_generation :int =0 
    def fresh (self ,now :float )->bool :
        return bool (self .final_url )and now <self .expires_at 
    def stale_usable (self ,now :float ,ttl :float )->bool :
        return bool (self .final_url )and ttl >0.0 and (now <self .expires_at +ttl )
    @classmethod 
    def from_dict (cls ,d :dict )->'ChannelEntry':
        kwargs ={}
        for f in dataclasses .fields (cls ):
            v =d .get (f .name ,f .default if f .default is not dataclasses .MISSING else None )
            if f .name =='playback_headers':
                v =dict (v )if isinstance (v ,dict )else {}
            kwargs [f .name ]=v 
        return cls (**kwargs )
@dataclasses .dataclass 
class PlaylistCacheEntry :
    body :str =''
    content_type :str =''
    cached_at :float =0.0 
    expires_at :float =0.0 
    final_url :str =''
    android_id :str =''
    proxy_origin :str =''
    proxy_prefix :str =''
@dataclasses .dataclass 
class PlaylistCacheProbe :
    state :str =''
    age_ms :int |None =None 
@dataclasses .dataclass 
class AppStartResult :
    session_key :str =''
@dataclasses .dataclass 
class Live01Result :
    live_url :str =''
    rate :str =''
    rate_name :str =''
@dataclasses .dataclass 
class VdnGetStreamResult :
    final_url :str =''
    app_sign :str =''
    app_random_str :str =''
def inspect_playlist_cache (cached ,entry :ChannelEntry ,proxy_origin :str ,proxy_prefix ,now :float )->PlaylistCacheProbe :
    if cached is None :
        return PlaylistCacheProbe (state ='miss:not_found',age_ms =None )
    age_ms =int (rust_round (max (0.0 ,now -cached .cached_at )*1000.0 ))
    fresh =now <cached .expires_at 
    same_final_url =cached .final_url ==entry .final_url 
    same_android_id =cached .android_id ==entry .android_id 
    same_origin =cached .proxy_origin ==proxy_origin 
    same_prefix =cached .proxy_prefix ==(proxy_prefix or '')
    if fresh and same_final_url and same_android_id and same_origin and same_prefix :
        return PlaylistCacheProbe (state ='hit',age_ms =age_ms )
    reasons =[]
    if not fresh :
        reasons .append ('expired')
    if not same_final_url :
        reasons .append ('final_url_changed')
    if not same_android_id :
        reasons .append ('android_id_changed')
    if not same_origin :
        reasons .append ('origin_changed')
    if not same_prefix :
        reasons .append ('prefix_changed')
    if not reasons :
        reasons .append ('unknown')
    return PlaylistCacheProbe (state ='miss:'+'+'.join (reasons ),age_ms =age_ms )
DEVICE_PROFILE_POOL =[{'source':'sony_8k_pool.XR-85Z9K','brand':'Sony','manufacturer':'Sony','model':'XR-85Z9K','report_model':'XR85Z9K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_85Z9K','screen_param':'7680-4320-280','cast_model':'XR-85Z9K'},{'source':'sony_8k_pool.XR-75Z9K','brand':'Sony','manufacturer':'Sony','model':'XR-75Z9K','report_model':'XR75Z9K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_75Z9K','screen_param':'7680-4320-260','cast_model':'XR-75Z9K'},{'source':'sony_8k_pool.XR-85Z9J','brand':'Sony','manufacturer':'Sony','model':'XR-85Z9J','report_model':'XR85Z9J','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2021.XR_85Z9J','screen_param':'7680-4320-280','cast_model':'XR-85Z9J'},{'source':'sony_8k_pool.XR-75Z9J','brand':'Sony','manufacturer':'Sony','model':'XR-75Z9J','report_model':'XR75Z9J','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2021.XR_75Z9J','screen_param':'7680-4320-260','cast_model':'XR-75Z9J'},{'source':'sony_8k_pool.KD-98ZG9','brand':'Sony','manufacturer':'Sony','model':'KD-98ZG9','report_model':'KD98ZG9','hardware':'mt5893','board':'mt5893','version_id':'SONYTV.2019.KD_98ZG9','screen_param':'7680-4320-320','cast_model':'KD-98ZG9'},{'source':'sony_8k_pool.KD-85ZG9','brand':'Sony','manufacturer':'Sony','model':'KD-85ZG9','report_model':'KD85ZG9','hardware':'mt5893','board':'mt5893','version_id':'SONYTV.2019.KD_85ZG9','screen_param':'7680-4320-280','cast_model':'KD-85ZG9'},{'source':'sony_8k_pool.KD-85ZH8','brand':'Sony','manufacturer':'Sony','model':'KD-85ZH8','report_model':'KD85ZH8','hardware':'mt5893','board':'mt5893','version_id':'SONYTV.2020.KD_85ZH8','screen_param':'7680-4320-280','cast_model':'KD-85ZH8'},{'source':'sony_8k_pool.KD-75ZH8','brand':'Sony','manufacturer':'Sony','model':'KD-75ZH8','report_model':'KD75ZH8','hardware':'mt5893','board':'mt5893','version_id':'SONYTV.2020.KD_75ZH8','screen_param':'7680-4320-260','cast_model':'KD-75ZH8'},{'source':'samsung_8k_pool.QA85QN900A','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN900A','report_model':'QA85QN900A','hardware':'s5e9925','board':'neo8k','version_id':'SAMSUNGTV.2021.QN900A','screen_param':'7680-4320-280','cast_model':'QA85QN900A'},{'source':'samsung_8k_pool.QA75QN900A','brand':'Samsung','manufacturer':'Samsung','model':'QA75QN900A','report_model':'QA75QN900A','hardware':'s5e9925','board':'neo8k','version_id':'SAMSUNGTV.2021.QN900A','screen_param':'7680-4320-260','cast_model':'QA75QN900A'},{'source':'samsung_8k_pool.QA85QN900B','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN900B','report_model':'QA85QN900B','hardware':'s5e9925','board':'neo8k','version_id':'SAMSUNGTV.2022.QN900B','screen_param':'7680-4320-280','cast_model':'QA85QN900B'},{'source':'samsung_8k_pool.QA75QN900B','brand':'Samsung','manufacturer':'Samsung','model':'QA75QN900B','report_model':'QA75QN900B','hardware':'s5e9925','board':'neo8k','version_id':'SAMSUNGTV.2022.QN900B','screen_param':'7680-4320-260','cast_model':'QA75QN900B'},{'source':'samsung_8k_pool.QA85QN900C','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN900C','report_model':'QA85QN900C','hardware':'s5e9935','board':'neo8k','version_id':'SAMSUNGTV.2023.QN900C','screen_param':'7680-4320-280','cast_model':'QA85QN900C'},{'source':'samsung_8k_pool.QA75QN900C','brand':'Samsung','manufacturer':'Samsung','model':'QA75QN900C','report_model':'QA75QN900C','hardware':'s5e9935','board':'neo8k','version_id':'SAMSUNGTV.2023.QN900C','screen_param':'7680-4320-260','cast_model':'QA75QN900C'},{'source':'samsung_8k_pool.QA85QN900D','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN900D','report_model':'QA85QN900D','hardware':'s5e9945','board':'neo8k','version_id':'SAMSUNGTV.2024.QN900D','screen_param':'7680-4320-280','cast_model':'QA85QN900D'},{'source':'samsung_8k_pool.QA98QN990C','brand':'Samsung','manufacturer':'Samsung','model':'QA98QN990C','report_model':'QA98QN990C','hardware':'s5e9935','board':'neo8k','version_id':'SAMSUNGTV.2023.QN990C','screen_param':'7680-4320-320','cast_model':'QA98QN990C'},{'source':'samsung_8k_pool.QA85QN800C','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN800C','report_model':'QA85QN800C','hardware':'s5e9935','board':'neo8k','version_id':'SAMSUNGTV.2023.QN800C','screen_param':'7680-4320-280','cast_model':'QA85QN800C'},{'source':'samsung_8k_pool.QA75QN800D','brand':'Samsung','manufacturer':'Samsung','model':'QA75QN800D','report_model':'QA75QN800D','hardware':'s5e9945','board':'neo8k','version_id':'SAMSUNGTV.2024.QN800D','screen_param':'7680-4320-260','cast_model':'QA75QN800D'},{'source':'lg_8k_pool.OLED88Z1PCA','brand':'LG','manufacturer':'LGE','model':'OLED88Z1PCA','report_model':'OLED88Z1PCA','hardware':'alpha9gen4','board':'lg8k','version_id':'LGTV.2021.OLED88Z1','screen_param':'7680-4320-320','cast_model':'OLED88Z1PCA'},{'source':'lg_8k_pool.OLED77Z1PCA','brand':'LG','manufacturer':'LGE','model':'OLED77Z1PCA','report_model':'OLED77Z1PCA','hardware':'alpha9gen4','board':'lg8k','version_id':'LGTV.2021.OLED77Z1','screen_param':'7680-4320-260','cast_model':'OLED77Z1PCA'},{'source':'lg_8k_pool.OLED88Z2PCA','brand':'LG','manufacturer':'LGE','model':'OLED88Z2PCA','report_model':'OLED88Z2PCA','hardware':'alpha9gen5','board':'lg8k','version_id':'LGTV.2022.OLED88Z2','screen_param':'7680-4320-320','cast_model':'OLED88Z2PCA'},{'source':'lg_8k_pool.OLED77Z2PCA','brand':'LG','manufacturer':'LGE','model':'OLED77Z2PCA','report_model':'OLED77Z2PCA','hardware':'alpha9gen5','board':'lg8k','version_id':'LGTV.2022.OLED77Z2','screen_param':'7680-4320-260','cast_model':'OLED77Z2PCA'},{'source':'lg_8k_pool.OLED88Z3PCA','brand':'LG','manufacturer':'LGE','model':'OLED88Z3PCA','report_model':'OLED88Z3PCA','hardware':'alpha9gen6','board':'lg8k','version_id':'LGTV.2023.OLED88Z3','screen_param':'7680-4320-320','cast_model':'OLED88Z3PCA'},{'source':'lg_8k_pool.OLED77Z3PCA','brand':'LG','manufacturer':'LGE','model':'OLED77Z3PCA','report_model':'OLED77Z3PCA','hardware':'alpha9gen6','board':'lg8k','version_id':'LGTV.2023.OLED77Z3','screen_param':'7680-4320-260','cast_model':'OLED77Z3PCA'},{'source':'lg_8k_pool.OLED88Z4PCA','brand':'LG','manufacturer':'LGE','model':'OLED88Z4PCA','report_model':'OLED88Z4PCA','hardware':'alpha9gen7','board':'lg8k','version_id':'LGTV.2024.OLED88Z4','screen_param':'7680-4320-320','cast_model':'OLED88Z4PCA'},{'source':'lg_8k_pool.86QNED99','brand':'LG','manufacturer':'LGE','model':'86QNED99','report_model':'86QNED99','hardware':'alpha9gen4','board':'lg8k','version_id':'LGTV.2021.86QNED99','screen_param':'7680-4320-300','cast_model':'86QNED99'},{'source':'sony_4k_pool.XR-85X95K','brand':'Sony','manufacturer':'Sony','model':'XR-85X95K','report_model':'XR85X95K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_85X95K','screen_param':'3840-2160-300','cast_model':'XR-85X95K'},{'source':'sony_4k_pool.XR-75X95K','brand':'Sony','manufacturer':'Sony','model':'XR-75X95K','report_model':'XR75X95K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_75X95K','screen_param':'3840-2160-280','cast_model':'XR-75X95K'},{'source':'sony_4k_pool.XR-65X90K','brand':'Sony','manufacturer':'Sony','model':'XR-65X90K','report_model':'XR65X90K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_65X90K','screen_param':'3840-2160-260','cast_model':'XR-65X90K'},{'source':'sony_4k_pool.XR-55X90K','brand':'Sony','manufacturer':'Sony','model':'XR-55X90K','report_model':'XR55X90K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_55X90K','screen_param':'3840-2160-240','cast_model':'XR-55X90K'},{'source':'sony_4k_pool.XR-65A95K','brand':'Sony','manufacturer':'Sony','model':'XR-65A95K','report_model':'XR65A95K','hardware':'mt5895','board':'mt5895','version_id':'SONYTV.2022.XR_65A95K','screen_param':'3840-2160-260','cast_model':'XR-65A95K'},{'source':'samsung_4k_pool.QA85QN90C','brand':'Samsung','manufacturer':'Samsung','model':'QA85QN90C','report_model':'QA85QN90C','hardware':'s5e9935','board':'neo4k','version_id':'SAMSUNGTV.2023.QN90C','screen_param':'3840-2160-300','cast_model':'QA85QN90C'},{'source':'samsung_4k_pool.QA75QN90C','brand':'Samsung','manufacturer':'Samsung','model':'QA75QN90C','report_model':'QA75QN90C','hardware':'s5e9935','board':'neo4k','version_id':'SAMSUNGTV.2023.QN90C','screen_param':'3840-2160-280','cast_model':'QA75QN90C'},{'source':'samsung_4k_pool.QA65QN90C','brand':'Samsung','manufacturer':'Samsung','model':'QA65QN90C','report_model':'QA65QN90C','hardware':'s5e9935','board':'neo4k','version_id':'SAMSUNGTV.2023.QN90C','screen_param':'3840-2160-260','cast_model':'QA65QN90C'},{'source':'samsung_4k_pool.QA55QN90C','brand':'Samsung','manufacturer':'Samsung','model':'QA55QN90C','report_model':'QA55QN90C','hardware':'s5e9935','board':'neo4k','version_id':'SAMSUNGTV.2023.QN90C','screen_param':'3840-2160-240','cast_model':'QA55QN90C'},{'source':'samsung_4k_pool.QA65S95C','brand':'Samsung','manufacturer':'Samsung','model':'QA65S95C','report_model':'QA65S95C','hardware':'s5e9935','board':'oled4k','version_id':'SAMSUNGTV.2023.S95C','screen_param':'3840-2160-260','cast_model':'QA65S95C'},{'source':'lg_4k_pool.OLED83C3PCA','brand':'LG','manufacturer':'LGE','model':'OLED83C3PCA','report_model':'OLED83C3PCA','hardware':'alpha9gen6','board':'lg4k','version_id':'LGTV.2023.OLED83C3','screen_param':'3840-2160-300','cast_model':'OLED83C3PCA'},{'source':'lg_4k_pool.OLED77C3PCA','brand':'LG','manufacturer':'LGE','model':'OLED77C3PCA','report_model':'OLED77C3PCA','hardware':'alpha9gen6','board':'lg4k','version_id':'LGTV.2023.OLED77C3','screen_param':'3840-2160-280','cast_model':'OLED77C3PCA'},{'source':'lg_4k_pool.OLED65C3PCA','brand':'LG','manufacturer':'LGE','model':'OLED65C3PCA','report_model':'OLED65C3PCA','hardware':'alpha9gen6','board':'lg4k','version_id':'LGTV.2023.OLED65C3','screen_param':'3840-2160-260','cast_model':'OLED65C3PCA'},{'source':'lg_4k_pool.OLED55C3PCA','brand':'LG','manufacturer':'LGE','model':'OLED55C3PCA','report_model':'OLED55C3PCA','hardware':'alpha9gen6','board':'lg4k','version_id':'LGTV.2023.OLED55C3','screen_param':'3840-2160-240','cast_model':'OLED55C3PCA'},{'source':'lg_4k_pool.86QNED90','brand':'LG','manufacturer':'LGE','model':'86QNED90','report_model':'86QNED90','hardware':'alpha7gen5','board':'lg4k','version_id':'LGTV.2022.86QNED90','screen_param':'3840-2160-300','cast_model':'86QNED90'},{'source':'tcl_8k_pool.85X925PRO','brand':'TCL','manufacturer':'TCL','model':'85X925 PRO','report_model':'85X925PRO','hardware':'mt9615','board':'tcl8k','version_id':'TCLTV.2021.X925PRO','screen_param':'7680-4320-280','cast_model':'85X925 PRO'},{'source':'tcl_8k_pool.75X925PRO','brand':'TCL','manufacturer':'TCL','model':'75X925 PRO','report_model':'75X925PRO','hardware':'mt9615','board':'tcl8k','version_id':'TCLTV.2021.X925PRO','screen_param':'7680-4320-260','cast_model':'75X925 PRO'},{'source':'tcl_4k_pool.85C845','brand':'TCL','manufacturer':'TCL','model':'85C845','report_model':'85C845','hardware':'mt9615','board':'tcl4k','version_id':'TCLTV.2023.C845','screen_param':'3840-2160-300','cast_model':'85C845'},{'source':'tcl_4k_pool.75C845','brand':'TCL','manufacturer':'TCL','model':'75C845','report_model':'75C845','hardware':'mt9615','board':'tcl4k','version_id':'TCLTV.2023.C845','screen_param':'3840-2160-280','cast_model':'75C845'},{'source':'tcl_4k_pool.65C845','brand':'TCL','manufacturer':'TCL','model':'65C845','report_model':'65C845','hardware':'mt9615','board':'tcl4k','version_id':'TCLTV.2023.C845','screen_param':'3840-2160-260','cast_model':'65C845'},{'source':'tcl_4k_pool.75C745','brand':'TCL','manufacturer':'TCL','model':'75C745','report_model':'75C745','hardware':'mt9615','board':'tcl4k','version_id':'TCLTV.2023.C745','screen_param':'3840-2160-280','cast_model':'75C745'},{'source':'tcl_4k_pool.65C745','brand':'TCL','manufacturer':'TCL','model':'65C745','report_model':'65C745','hardware':'mt9615','board':'tcl4k','version_id':'TCLTV.2023.C745','screen_param':'3840-2160-260','cast_model':'65C745'},{'source':'changhong_4k_pool.U65G7','brand':'CHANGHONG','manufacturer':'CHANGHONG','model':'U65G7','report_model':'U65G7','hardware':'mt9632','board':'changhong4k','version_id':'CHANGHONGTV.2022.U65G7','screen_param':'3840-2160-260','cast_model':'U65G7'},{'source':'changhong_4k_pool.U55G7','brand':'CHANGHONG','manufacturer':'CHANGHONG','model':'U55G7','report_model':'U55G7','hardware':'mt9632','board':'changhong4k','version_id':'CHANGHONGTV.2022.U55G7','screen_param':'3840-2160-240','cast_model':'U55G7'},{'source':'changhong_4k_pool.L55QCN1','brand':'CHANGHONG','manufacturer':'CHANGHONG','model':'L55QCN1','report_model':'L55QCN1','hardware':'mt9632','board':'changhong4k','version_id':'CHANGHONGTV.2021.L55QCN1','screen_param':'3840-2160-240','cast_model':'L55QCN1'},{'source':'changhong_4k_pool.U43QCN1','brand':'CHANGHONG','manufacturer':'CHANGHONG','model':'U43QCN1','report_model':'U43QCN1','hardware':'mt9632','board':'changhong4k','version_id':'CHANGHONGTV.2021.U43QCN1','screen_param':'3840-2160-220','cast_model':'U43QCN1'},{'source':'changhong_4k_pool.UD65YC5500UA','brand':'CHANGHONG','manufacturer':'CHANGHONG','model':'UD65YC5500UA','report_model':'UD65YC5500UA','hardware':'mt9632','board':'changhong4k','version_id':'CHANGHONGTV.2020.UD65YC5500UA','screen_param':'3840-2160-260','cast_model':'UD65YC5500UA'}]
def random_device_template ()->dict :
    pool_8k =[t for t in DEVICE_PROFILE_POOL if '8k'in t .get ('source','')]
    return secrets .choice (pool_8k if pool_8k else DEVICE_PROFILE_POOL )
def device_profile_from_template (template :dict ,android_id :str ,mac :str )->DeviceProfile :
    brand_id =sanitize_profile_id (template ['brand'])
    model_id =sanitize_profile_id (template ['model'])
    device =f'{brand_id }_{model_id }'
    product =f'{brand_id }_{model_id }'
    return DeviceProfile (android_id =android_id ,mac =mac ,hardware =template ['hardware'],board =template ['board'],brand =template ['brand'],device =device ,manufacturer =template ['manufacturer'],model =template ['model'],product =product ,tags ='release-keys',build_type ='user',user ='build',resolution =resolution_from_screen_param (template ['screen_param']),display =f"{template ['model']}-user 13 {template ['version_id']} 2024 release-keys",version_id =template ['version_id'],host =f'{brand_id }-tv-build',fingerprint =f"{template ['manufacturer']}/{product }/{device }:13/{template ['version_id']}/2024:user/release-keys",report_model =template ['report_model'])
def default_device_state ()->DeviceState :
    template =random_device_template ()
    profile =device_profile_from_template (template ,random_hex_string (16 ),random_mac_address ())
    return DeviceState (schema_version =1 ,profile_source =template ['source'],profile =profile ,screen_param =template ['screen_param'],cast_model =template ['cast_model'],x_uid =compute_x_uid (profile ),cloud_guid ='',registered_at =0.0 ,updated_at =now_f64 ())
def create_and_save_new_device (path :str )->DeviceState :
    new_state =default_device_state ()
    new_state .updated_at =now_f64 ()
    try :
        save_device_state (path ,new_state )
    except OSError :
        pass 
    return new_state 
def binary_dir ()->str :
    return os .path .dirname (os .path .abspath (__file__ ))or '.'
def load_device_state (path :str ):
    try :
        with open (path ,encoding ='utf-8')as f :
            text =f .read ()
    except OSError :
        return (default_device_state (),False )
    try :
        data =json .loads (text )
    except ValueError :
        return (default_device_state (),False )
    try :
        profile =DeviceProfile .from_dict (data .get ('profile',{}))
        state =DeviceState (schema_version =int (data .get ('schema_version',1 )),profile_source =str (data .get ('profile_source','')),profile =profile ,screen_param =str (data .get ('screen_param','')),cast_model =str (data .get ('cast_model','')),x_uid =str (data .get ('x_uid','')),cloud_guid =str (data .get ('cloud_guid','')),registered_at =float (data .get ('registered_at',0.0 )),updated_at =float (data .get ('updated_at',0.0 )))
    except (ValueError ,TypeError ,AttributeError ):
        return (default_device_state (),False )
    if len (state .profile .android_id )!=16 or not state .profile .mac :
        return (default_device_state (),False )
    state .x_uid =compute_x_uid (state .profile )
    if not state .screen_param :
        state .screen_param ='7680-4320-280'
    if not state .cast_model :
        state .cast_model =state .profile .model 
    return (state ,True )
def save_device_state (path :str ,state :DeviceState )->None :
    tmp_path =path +f'.tmp.{os .getpid ()}'
    try :
        parent =os .path .dirname (os .path .abspath (path ))
        if parent :
            os .makedirs (parent ,exist_ok =True )
        with open (tmp_path ,'w',encoding ='utf-8')as f :
            f .write (json .dumps (dataclasses .asdict (state ),indent =2 ,ensure_ascii =False ,sort_keys =True )+'\n')
            f .flush ()
            os .fsync (f .fileno ())
        os .replace (tmp_path ,path )
    except OSError :
        try :
            if os .path .exists (tmp_path ):
                os .remove (tmp_path )
        except OSError :
            pass 
def infer_os_version (profile :DeviceProfile )->str :
    if ':'in profile .fingerprint :
        tail =profile .fingerprint .split (':',1 )[1 ]
        if '/'in tail :
            return tail .split ('/',1 )[0 ]
    return ''
def infer_sdk_int (profile :DeviceProfile )->str :
    major =infer_os_version (profile ).split ('.')[0 ]if infer_os_version (profile )else ''
    return {'13':'33','12':'31','11':'30','10':'29','9':'28','8':'26','7':'24','6':'23'}.get (major ,'')
def compute_x_uid (profile :DeviceProfile )->str :
    build_identity_str ='1698'+profile .hardware +profile .board +profile .brand +profile .device +profile .manufacturer +profile .model +profile .product +profile .tags +profile .build_type +profile .user +profile .resolution +profile .mac 
    uuid_part =java_uuid_from_hashes (java_string_hashcode (build_identity_str ),java_string_hashcode (profile .model ))
    return sha1_upper (f'{profile .android_id }|{uuid_part }')
def build_identity (profile :DeviceProfile ,app_channel :str ,version :str )->Identity :
    x_uid =compute_x_uid (profile )
    x_fingerprint ,ts ,_day0 =compute_fingerprint (x_uid ,current_time_ms ())
    headers ={'Accept':'application/json','Accept-Language':DEFAULT_ACCEPT_LANGUAGE ,'Referer':'api.cctv.cn','User-Agent':'cctv_app_tv','UID':profile .android_id ,'appChannel':app_channel ,'X-Uid':x_uid ,'X-Fingerprint':x_fingerprint ,'X-Version':version ,'Content-Type':'application/json; charset=utf-8','Connection':'Keep-Alive','Accept-Encoding':'gzip','Cache-Control':'no-cache'}
    return Identity (x_uid =x_uid ,x_fingerprint =x_fingerprint ,fingerprint_timestamp_ms =ts ,headers =headers )
def next_request_timestamp_ms ()->int :
    return current_time_ms ()
def fresh_headers (template :dict ,content_type :str ,accept =None ,force_ts =None )->dict :
    headers ={}
    if accept is not None :
        headers ['Accept']=accept 
    req_ts =force_ts if force_ts is not None else next_request_timestamp_ms ()
    headers ['X-Timestamp']=str (req_ts )
    headers ['X-Nonce']=str (uuid .uuid4 ())
    for key in ('Accept-Language', 'Referer', 'User-Agent', 'UID', 'appChannel', 'X-Uid', 'X-Fingerprint', 'X-Version'):
        if key in template:
            headers[key] = template[key]
    if content_type :
        headers ['Content-Type']=content_type 
    for key in ('Connection','Accept-Encoding','Cache-Control'):
        if key in template :
            headers [key ]=template [key ]
    return headers 
def compact_json_bytes (value ,escape_forward_slashes :bool )->bytes :
    text =json .dumps (value ,separators =(',',':'),ensure_ascii =False ,sort_keys =True )
    if escape_forward_slashes :
        text =text .replace ('/','\\/')
    return text .encode ('utf-8')
def normalize_aes_key (value :str )->bytes :
    raw =value .encode ('utf-8')
    return (raw +b'\x00'*32 )[:32 ]
def aes_gcm_decrypt_b64 (value :str ,key :str )->str :
    try :
        raw =base64 .b64decode (value ,validate =True )
    except (binascii .Error ,ValueError )as e :
        raise YsptpError (f'base64 decode failed: {e }')
    if len (raw )<=12 :
        raise YsptpError ('AES-GCM payload too short')
    try :
        plain =aes_gcm_decrypt (normalize_aes_key (key ),raw [:12 ],raw [12 :])
    except ValueError :
        raise YsptpError ('AES-GCM decrypt failed')
    try :
        return plain .decode ('utf-8')
    except UnicodeDecodeError as e :
        raise YsptpError (f'AES-GCM plaintext is not UTF-8: {e }')
def aes_gcm_encrypt_b64 (value :str ,key :str )->str :
    nonce =secrets .token_bytes (12 )
    try :
        encrypted =aes_gcm_encrypt (normalize_aes_key (key ),nonce ,value .encode ('utf-8'))
    except ValueError :
        raise YsptpError ('AES-GCM encrypt failed')
    return base64 .b64encode (nonce +encrypted ).decode ('ascii')
def rsa_encrypt_device_id (device_id :str )->str :
    try :
        der =base64 .b64decode (RSA_PUBLIC_KEY_B64 ,validate =True )
    except (binascii .Error ,ValueError )as e :
        raise YsptpError (f'RSA public key base64 decode failed: {e }')
    n ,e =parse_spki_rsa_pubkey (der )
    k =(n .bit_length ()+7 )//8 
    hlen =32 
    chunk_size =k -2 *hlen -2 
    out =bytearray ()
    data =device_id .encode ('utf-8')
    for i in range (0 ,len (data ),chunk_size ):
        chunk =data [i :i +chunk_size ]
        out +=rsa_oaep_sha256_encrypt (der ,chunk ,secrets .token_bytes (hlen ))
    return base64 .b64encode (bytes (out )).decode ('ascii')
def report_model_from_build (profile :DeviceProfile )->str :
    return profile .model .replace (profile .manufacturer ,'').replace (' ','')
def app_start_field (value ,limit :int )->str :
    return str (value )[:limit ]if limit >=0 else str (value )
def build_report_common_value (profile :DeviceProfile ,x_uid :str ,app_channel :str ,version :str ,sdk_version :str ,data_time_ms :int )->dict :
    model =profile .report_model or report_model_from_build (profile )
    return {'cctv_id':app_start_field (x_uid ,64 ),'device_id':app_start_field (profile .android_id ,64 ),'idfa':'','idfv':'','user_id':'','app_key':app_start_field (REPORT_APP_KEY ,64 ),'imei':'','android_id':app_start_field (profile .android_id ,64 ),'mac':app_start_field (profile .mac ,64 ),'device_builder_type':app_start_field (profile .build_type ,64 ),'device_hardware':app_start_field (profile .hardware ,64 ),'device_board':app_start_field (profile .board ,64 ),'device_brand':app_start_field (profile .brand ,64 ),'device_params':app_start_field (profile .device ,64 ),'device_display':app_start_field (profile .display ,64 ),'device_version_id':app_start_field (profile .version_id ,64 ),'device_host':app_start_field (profile .host ,128 ),'device_product':app_start_field (profile .product ,64 ),'device_tags':app_start_field (profile .tags ,64 ),'device_user':app_start_field (profile .user ,30 ),'device_fingerprint':app_start_field (profile .fingerprint ,128 ),'device_manufacturer':app_start_field (profile .manufacturer ,64 ),'device_model':app_start_field (model ,50 ),'device_resolution':app_start_field (profile .resolution ,20 ),'system_type':'Android','device_type':'TV','app_language':'CHINESE','app_version':app_start_field (version ,30 ),'sdk_version':app_start_field (sdk_version ,30 ),'os_version':app_start_field (infer_os_version (profile ),20 ),'app_channel':app_start_field (app_channel ,50 ),'data_time':app_start_field (data_time_ms ,13 )}
def build_app_start_body (profile :DeviceProfile ,x_uid :str ,app_channel :str ,version :str ,data_time_ms :int )->dict :
    return {'key':'app_start_d1','value':build_report_common_value (profile ,x_uid ,app_channel ,version ,'',data_time_ms )}
def build_collect_headers (profile :DeviceProfile )->dict :
    release =infer_os_version (profile )
    return {'Content-type':'application/x-www-form-urlencoded','Charset':'UTF-8','User-Agent':'Dalvik/2.1.0 (Linux; U; Android '+(release if release else 'Android')+f'; {profile .model } Build/{profile .version_id })','Connection':'Keep-Alive','Accept-Encoding':'gzip'}
def parse_result_code (value )->int |None :
    if isinstance (value ,dict ):
        for key in ('result','code','errCode','errcode','ret'):
            if key in value :
                raw =value [key ]
                if isinstance (raw ,bool ):
                    continue 
                if isinstance (raw ,int ):
                    return raw 
                if isinstance (raw ,str ):
                    try :
                        return int (raw )
                    except ValueError :
                        pass 
        for key in ('data','error','response'):
            if key in value :
                found =parse_result_code (value [key ])
                if found is not None :
                    return found 
    return None 
def extract_guid (value )->str :
    if isinstance (value ,dict ):
        data =value .get ('data')
        if isinstance (data ,dict ):
            guid =data .get ('guid')
            if isinstance (guid ,str ):
                return guid 
    return ''
def root_headers (version :str )->dict :
    return {'X-Uid':'ROOT','X-Fingerprint':'ROOT','X-Nonce':str (uuid .uuid4 ()),'X-Timestamp':str (next_request_timestamp_ms ()),'X-Version':version ,'UID':'ROOT','Referer':'api.cctv.cn','User-Agent':'cctv_app_tv','appChannel':'ROOT','Connection':'Keep-Alive','Accept-Encoding':'gzip'}
def build_vdn_appcommon (version :str )->str :
    return json .dumps ({'adid':'','av':version ,'an':VDN_APP_NAME ,'ap':'cctv_app_tv'},separators =(',',':'),ensure_ascii =False ,sort_keys =True )
def url_host (url :str )->str :
    try :
        return urllib .parse .urlsplit (url ).hostname or ''
    except ValueError :
        return ''
def live_playback_host_needs_signed_headers (host :str )->bool :
    lower =host .lower ()
    return 'liveali'in lower or 'liveten'in lower 
def default_cctv_playback_headers (uid :str )->dict :
    return {'UID':uid ,'APPID':AK ,'Referer':'api.cctv.cn','User-Agent':'cctv_app_tv'}
def cctv_playback_headers_for_entry (entry :ChannelEntry )->dict :
    headers =default_cctv_playback_headers (entry .android_id )
    for key in ('UID','APPID','APPRANDOMSTR','Referer','User-Agent','APPSIGN'):
        value =entry .playback_headers .get (key )
        if value :
            headers [key ]=value 
    return headers 
def entry_missing_signed_playback_headers (entry :ChannelEntry )->bool :
    host =entry .final_host or url_host (entry .final_url )
    if not live_playback_host_needs_signed_headers (host ):
        return False 
    for key in ('APPID','APPSIGN','APPRANDOMSTR'):
        value =entry .playback_headers .get (key ,'')
        if not value .strip ():
            return True 
    return False 
def ts_path_matches_final_url (ts_path :str ,final_url :str )->bool :
    try :
        parsed =urllib .parse .urlsplit (final_url )
    except ValueError :
        return False 
    prefix =parsed .path 
    if prefix .endswith ('.m3u8'):
        prefix =prefix [:-len ('.m3u8')]
    return bool (prefix )and ts_path .startswith (prefix )
def generate_app_random_str ()->str :
    return f'{secrets .randbits (32 ):08x}-0000-{secrets .randbits (32 )&65535 :04x}-0000-00000000{secrets .randbits (32 )&65535 :04x}'
def compute_vdn_code (app_secret :str ,random_str =None ):
    r =random_str if random_str is not None else generate_app_random_str ()
    return (md5_hex (f'{AK }{app_secret }{r }'),r )
def is_ts_url (value :str )->bool :
    try :
        path =urllib .parse .urlsplit (value ).path 
    except ValueError :
        return False 
    return path .lower ().endswith ('.ts')
def _rs_lines (text :str ):
    norm =text .replace ('\r\n','\n')
    lines =norm .split ('\n')
    if norm .endswith ('\n'):
        lines .pop ()
    return [ln [:-1 ]if ln .endswith ('\r')else ln for ln in lines ]
def rewrite_playlist_urls (text :str ,base_url :str )->str :
    try :
        parts =urllib .parse .urlsplit (base_url )
        has_base =bool (parts .scheme and parts .netloc )
    except ValueError :
        has_base =False 
    out =[]
    for line in _rs_lines (text ):
        stripped =line .strip ()
        if has_base and stripped.startswith('#EXT-X-') and 'URI="' in stripped:
            line = re.sub(r'([:,]URI=")([^"]+)(")', lambda m: m[1] + urllib.parse.urljoin(base_url, m[2]) + m[3], line)
        if not stripped or stripped .startswith ('#'):
            out .append (line )
        elif has_base :
            out .append (urllib .parse .urljoin (base_url ,stripped ))
        else :
            out .append (stripped )
    return ''.join ((ln +'\n'for ln in out ))
def header_value_clean (value :str )->str :
    return value .replace ('\r','').replace ('\n','')
def form_urlencode_value (s :str )->str :
    out =[]
    for byte in s .encode ('utf-8'):
        ch =chr (byte )
        if ch .isascii ()and (ch .isalnum ()or ch in '*-._'):
            out .append (ch )
        elif byte ==32 :
            out .append ('+')
        else :
            out .append (f'%{byte :02X}')
    return ''.join (out )
def form_encode (pairs )->bytes :
    return '&'.join ((f'{form_urlencode_value (k )}={form_urlencode_value (v )}'for k ,v in pairs )).encode ('utf-8')
def _normalize_network_error (e :Exception )->str :
    if isinstance (e ,ConnectionRefusedError ):
        return f'connection refused: {e }'
    if isinstance (e ,ConnectionResetError ):
        return f'connection reset by peer: {e }'
    if isinstance (e ,(socket .timeout ,TimeoutError )):
        return f'operation timed out: {e }'
    if isinstance (e ,socket .gaierror ):
        return f'failed to lookup address: {e }'
    if isinstance (e ,urllib .error .URLError ):
        reason =e .reason 
        if isinstance (reason ,Exception ):
            return _normalize_network_error (reason )
        return f'network error: {e }'
    return f'network error: {e }'
class HttpResponse :
    def __init__ (self ,status :int ,reason :str ,headers :dict ,body :bytes ):
        self .status =status 
        self .reason =reason 
        self .headers =headers 
        self .body =body 
    def text (self )->str :
        return self .body .decode ('utf-8',errors ='replace')
class HttpClient :
    def __init__ (self ,timeout :float ,insecure_tls :bool ):
        self ._timeout =max (timeout ,0.1 )
        if insecure_tls :
            self ._ctx =ssl ._create_unverified_context ()
        else :
            self ._ctx =ssl .create_default_context ()
        jar =http .cookiejar .CookieJar ()
        https_handler =urllib .request .HTTPSHandler (context =self ._ctx )
        self ._opener =urllib .request .build_opener (urllib .request .ProxyHandler ({}),urllib .request .HTTPCookieProcessor (jar ),https_handler )
        self ._jar =jar 
    def _send (self ,method :str ,url :str ,headers :dict ,data :bytes |None )->HttpResponse :
        req =urllib .request .Request (url ,data =data ,method =method )
        for k ,v in headers .items ():
            req .add_header (k ,v )
        try :
            try :
                with self ._opener .open (req ,timeout =self ._timeout )as resp :
                    status =resp .status 
                    reason =resp .reason or ''
                    hdrs ={k .lower ():v for k ,v in resp .headers .items ()}
                    body =resp .read ()
            except urllib .error .HTTPError as e :
                status =e .code 
                reason =e .reason or ''
                try :
                    hdrs ={k .lower ():v for k ,v in e .headers .items ()}if e .headers else {}
                except Exception :
                    hdrs ={}
                try :
                    body =e .read ()
                except Exception :
                    body =b''
        except Exception as e :
            raise YsptpError (_normalize_network_error (e ))
        if 'gzip'in hdrs .get ('content-encoding','').lower ():
            try :
                body =gzip .decompress (body )
            except (OSError ,EOFError ):
                pass 
        return HttpResponse (status ,reason ,hdrs ,body )
    def get (self ,url :str ,headers :dict )->HttpResponse :
        return self ._send ('GET',url ,headers ,None )
    def post_bytes (self ,url :str ,headers :dict ,data :bytes )->HttpResponse :
        return self ._send ('POST',url ,headers ,data )
    def post_json (self ,url :str ,headers :dict ,body )->HttpResponse :
        data =json .dumps (body ,separators =(',',':'),ensure_ascii =False ,sort_keys =True ).encode ('utf-8')
        return self ._send ('POST',url ,headers ,data )
    def post_form (self ,url :str ,headers :dict ,pairs )->HttpResponse :
        return self ._send ('POST',url ,headers ,form_encode (pairs ))
def response_json (resp :HttpResponse ):
    status =resp .status 
    text =resp .text ()
    try :
        value =json .loads (text )
    except ValueError :
        value =None 
    return (status ,text ,value )
def http_status_text (status :int ,reason :str )->str :
    return f'{status } {reason }'.strip ()if reason else str (status )
class ResolverState :
    def __init__ (self ):
        self .cache :dict [str ,ChannelEntry ]={}
        self .playlist_cache :dict [str ,PlaylistCacheEntry ]={}
        self .background_refreshing :dict [str ,float ]={}
        self .channel_failures :dict [str ,tuple [float ,str ,int ]]={}
        self .generation =0 
        self .session_generation =0 
        self .sessions :dict [int ,AppSession ]={}
        self .channel_slot_map :dict [str ,int ]={}
        self .slot_last_reset :dict [int ,float ]={}
        self .last_control_request_at =0.0 
        self .last_business_end_at =0.0 
        self .refreshing_channel =''
        self .last_error =''
        self .last_error_at =0.0 
        self .identity_reset_error_count =0 
        self .channel_last_access :dict [str ,float ]={}
        self .identity_reset_count =0 
        self .last_identity_reset_at =0.0 
        self .last_identity_reset_reason =''
        self .ad_display =False 
        self .zap_channel =''
        self .zap_time =0.0 
        self .zap_pending =''
        self .zap_generation =0 
        self .zap_times :dict [str ,float ]={}
        self .zap_pending_channels :set [str ]=set ()
        self .zap_generations :dict [str ,int ]={}
        self .last_device_wipe_at =0.0 
        self .device_wipe_day =''
        self .device_wipe_count =0 
    @property 
    def app_session (self ):
        return self .sessions .get (0 )or (list (self .sessions .values ())[0 ]if self .sessions else None )
    @app_session .setter 
    def app_session (self ,val ):
        if val is not None :
            self .sessions [0 ]=val 
        else :
            self .sessions .pop (0 ,None )
@dataclasses .dataclass 
class AppSession :
    profile :DeviceProfile 
    identity :Identity 
    client :HttpClient 
    session_key :str 
    cloud_guid :str 
    version :str 
    screen_param :str 
    cast_model :str 
    created_at :float 
    generation :int 
    last_heartbeat_at :float 
    heartbeat_count :int 
    last_heartbeat_result :str 
    last_heartbeat_error :str 
    linked_channels :set =dataclasses .field (default_factory =set )
class RefreshQueue :
    def __init__ (self ):
        self .cond =threading .Condition ()
        self .queued :collections .deque [str ]=collections .deque ()
        self .queued_channels :dict [str ,float ]={}
        self .running_channel =''
        self .running_started_at =0.0 
        self .enqueued_total =0 
        self .dropped_total =0 
        self .completed_total =0 
        self .failed_total =0 
        self .last_enqueued_at =0.0 
        self .last_finished_at =0.0 
        self .last_dropped_at =0.0 
        self .last_drop_reason =''
class HttpQueue :
    def __init__ (self ):
        self .cond =threading .Condition ()
        self .queued :collections .deque =collections .deque ()
        self .active_workers =0 
        self .enqueued_total =0 
        self .rejected_total =0 
        self .completed_total =0 
        self .panicked_total =0 
        self .last_enqueued_at =0.0 
        self .last_completed_at =0.0 
        self .last_rejected_at =0.0 
class Resolver :
    def __init__ (self ,args :argparse .Namespace ):
        self .args =args 
        self .generic_client =HttpClient (args .timeout ,args .insecure_tls )
        self .state =ResolverState ()
        self .state_lock =threading .Lock ()
        self .control_lock =threading .RLock ()
        self .playlist_locks_lock =threading .Lock ()
        self .playlist_locks :dict [str ,threading .Lock ]={}
        self .refresh_queue =RefreshQueue ()
        self .http_queue =HttpQueue ()
        # 内置凭证遍历选主：记录每个槽被实测失效的时间，TTL 内不再重复尝试，
        # 避免 400 风暴时把 4 套凭证挨个打一遍。槽 0 是当前主凭证。
        self ._cred_bad_until :dict [int ,float ]={}
        # 播放中高码率失败后的升档退避：频道 -> (禁止升档截止时刻, 连续失败次数)。
        # 失败一次后逐步拉长再次尝试升档的间隔，避免"升档->失败->降档->
        # 凭证切换清冷却->立刻又升档"的反复横跳（表现为快进一下+卡住一会）。
        # 这份记录独立于 channel_failures，凭证切换清失败记录时不会被抹掉。
        self ._upgrade_backoff :dict [str ,tuple ]={}
        self .state .cache =load_cache (args .meta_json )
    def start_heartbeat (self ):
        def loop ():
            while True :
                time .sleep (max (self .args .heartbeat_interval ,1.0 ))
                try :
                    self .send_heartbeat ()
                except Exception :
                    pass 
        t =threading .Thread (target =loop ,daemon =True ,name ='heartbeat-keeper')
        t .start ()
    def start_refresh_worker (self ):
        t =threading .Thread (target =self .refresh_worker_loop ,daemon =True ,name ='refresh-worker')
        t .start ()
    def enqueue_background_refresh (self ,channel :str ):
        now =now_f64 ()
        q =self .refresh_queue 
        with q .cond :
            if q .running_channel ==channel or channel in q .queued_channels :
                return ('already_active','')
            limit =int (self .args .background_refresh_queue_limit )
            if limit ==0 or len (q .queued )>=limit :
                q .dropped_total +=1 
                q .last_dropped_at =now 
                if limit ==0 :
                    q .last_drop_reason =f'background refresh queue disabled; channel={channel }'
                else :
                    q .last_drop_reason =f'background refresh queue full ({len (q .queued )}/{limit }); channel={channel }'
                return ('rejected',q .last_drop_reason )
            q .queued .append (channel )
            q .queued_channels [channel ]=now 
            q .enqueued_total +=1 
            q .last_enqueued_at =now 
            q .cond .notify ()
            return ('enqueued','')
    def refresh_worker_loop (self ):
        q =self .refresh_queue 
        while True :
            with q .cond :
                while not q .queued :
                    q .cond .wait ()
                channel =q .queued .popleft ()
                q .queued_channels .pop (channel ,None )
                q .running_channel =channel 
                q .running_started_at =now_f64 ()
            ok =self .refresh_channel_background (channel )
            with q .cond :
                q .running_channel =''
                q .running_started_at =0.0 
                q .last_finished_at =now_f64 ()
                if ok :
                    q .completed_total +=1 
                else :
                    q .failed_total +=1 
    @contextlib .contextmanager 
    def control_request_slot (self ,_label :str ):
        min_interval =max (0.0 ,float (self .args .refresh_interval ))
        while True :
            with self .state_lock :
                last =self .state .last_control_request_at 
                wait =0.0 if last <=0.0 else min_interval -(now_f64 ()-last )
            if wait <=0.0 :
                break 
            time .sleep (wait )
        jitter =self .control_step_jitter_duration ()
        if jitter is not None :
            time .sleep (jitter )
        try :
            yield 
        finally :
            with self .state_lock :
                self .state .last_control_request_at =now_f64 ()
    def control_step_jitter_duration (self ):
        min_ms =int (self .args .control_step_jitter_min_ms )
        max_ms =int (self .args .control_step_jitter_max_ms )
        if max_ms ==0 :
            return None 
        upper =max (max_ms ,min_ms )
        span =upper -min_ms 
        extra =secrets .randbelow (span +1 )if span else 0 
        return (min_ms +extra )/1000.0 
    def app_session_fresh (self ,sess :AppSession )->bool :
        return float (self .args .session_ttl )<=0.0 or now_f64 ()-sess .created_at <float (self .args .session_ttl )
    def app_session_ttl_remaining (self ,sess :AppSession ):
        if float (self .args .session_ttl )<=0.0 :
            return None 
        return float (self .args .session_ttl )-(now_f64 ()-sess .created_at )
    def slot_device_json_path (self ,slot :int )->str :
        base =self .args .device_json 
        if slot ==0 :
            return base 
        root ,ext =os .path .splitext (base )
        return f'{root }-slot{slot }{ext }'
    def evict_idle_links (self ,app_session ,idle_sec =15.0 ):
        now =now_f64 ()
        with self .state_lock :
            last =dict (self .state .channel_last_access )
        for ch_slug in list (app_session .linked_channels ):
            if now -last .get (ch_slug ,0.0 )>idle_sec :
                app_session .linked_channels .discard (ch_slug )
    def zap_debounced (self ,channel :str )->bool :
        if channel in TRUE_4K_CHANNELS :
            return False 
        try :
            debounce =float (getattr (self .args ,'zap_debounce',10.0 ))
        except (TypeError ,ValueError ):
            debounce =10.0 
        if debounce <=0.0 :
            return False 
        now =now_f64 ()
        with self .state_lock :
            entry =self .state .cache .get (channel )
            if entry is not None and entry .fresh (now )and not entry_missing_signed_playback_headers (entry ):
                return False 
            sess =self .state .sessions .get (0 )
            if sess is not None and channel in sess .linked_channels and entry is not None and (now -entry .expires_at <30.0 ):
                return False 
            self .state .zap_channel =channel 
            if channel in self .state .zap_pending_channels :
                return True 
            ch_zap_time =self .state .zap_times .get (channel ,0.0 )
            if ch_zap_time <=0.0 or (now -ch_zap_time >max (debounce *3.0 ,30.0 )):
                ch_zap_time =now 
                self .state .zap_times [channel ]=now 
                self .state .zap_time =now 
            if now -ch_zap_time <debounce :
                self .state .zap_pending =channel 
                self .state .zap_pending_channels .add (channel )
                self .state .zap_generation +=1 
                gen =self .state .zap_generations .get (channel ,0 )+1 
                self .state .zap_generations [channel ]=gen 
                delay =max (0.1 ,debounce -(now -ch_zap_time ))
                threading .Thread (target =self ._zap_resolve_worker ,args =(channel ,gen ,delay ),daemon =True ).start ()
                return True 
            return False 
    def _zap_resolve_worker (self ,channel :str ,gen :int ,delay :float ):
        time .sleep (delay )
        now =now_f64 ()
        with self .state_lock :
            if gen !=self .state .zap_generations .get (channel ,0 ):
                self .state .zap_pending_channels .discard (channel )
                return 
            last_acc =self .state .channel_last_access .get (channel ,0.0 )
            if (now -last_acc >max (delay +2.0 ,12.0 ))or (self .state .zap_channel !=channel and now -last_acc >5.0 ):
                self .state .zap_pending_channels .discard (channel )
                self .state .zap_times .pop (channel ,None )
                if self .state .zap_pending ==channel :
                    self .state .zap_pending =''
                return 
        try :
            self .ensure_channel (channel ,force =True )
            log (f'[{channel }] 高码率后台预取完成, 继续停留将自动升级',min_interval =10.0 )
        except Exception as e :
            log (f'[{channel }] 高码率后台预取失败: {e }, 继续 1080p',min_interval =10.0 )
        finally :
            with self .state_lock :
                self .state .zap_pending_channels .discard (channel )
                if self .state .zap_pending ==channel :
                    self .state .zap_pending =''
    def _try_activate_credential (self ,slot :int )->bool :
        """用指定槽位的内置凭证尝试建立设备会话（真实 app/start + 心跳）。
        成功即把该凭证提升为主凭证（复制到 slot0 路径），重建并发池；失败返 False。
        只做验证，不覆盖被验证槽位自身文件（save_to_disk=False）。"""
        slot_path =self .slot_device_json_path (slot )
        if not os .path .exists (slot_path ):
            return False 
        try :
            sess =self .bootstrap_session (
                self .state .session_generation +1000 +slot ,
                save_to_disk =False ,fast =True ,device_json =slot_path )
        except Exception as e :
            log ('[设备] 凭证槽 %d 验证失败: %s'%(slot ,str (e )[:100] ),min_interval =20.0 )
            return False 
        if sess is None or not getattr (sess ,'session_key',''):
            return False 
        # 成功：把该凭证内容复制为主凭证，重建 session 与缓存
        main_path =self .slot_device_json_path (0 )
        try :
            if slot !=0 :
                shutil .copyfile (slot_path ,main_path )
        except OSError :
            pass 
        with self .state_lock :
            self .state .sessions .pop (0 ,None )
            self .state .session_generation +=1 
            sess .generation =self .state .session_generation 
            self .state .sessions [0 ]=sess 
            self .state .cache .clear ()
            self .state .playlist_cache .clear ()
            self .state .channel_failures .clear ()
            self .state .channel_last_access .clear ()
            # 清场只针对刚验证成功的槽：其它实测 400 的槽保留各自 TTL。
            # 原来这里全清，导致下一轮凭证切换又去验证必然失败的槽，白等
            # 约 3 秒；叠加分片代理耗时后正好顶穿播放器的停更重载窗口，
            # 表现为直播中卡住、左下角弹频道信息后自动重新载入。
            self ._cred_bad_until .pop (slot ,None )
        gu =getattr (sess ,'cloud_guid','')or ''
        log (f'[设备] 凭证槽 {slot } 可用，已提升为主凭证 (guid 尾 {gu [-6:]}，高码率池重建)')
        return True 

    def rotate_device_on_400 (self ,reason :str )->bool :
        """主凭证被判 400 时，遍历内置的全部凭证槽（0~3），用真实 app/start
        逐套验证，第一个可用者提升为主凭证。这样任一内置凭证失效都能自动
        切换到还有效的那套，无需等上游重新签发 guid（历史上云注册长期签不到）。
        """
        now =now_f64 ()
        with self .state_lock :
            if now -self .state .last_device_wipe_at <60.0 :
                return False 
            day =time .strftime ('%Y-%m-%d',time .localtime (now ))
            if self .state .device_wipe_day !=day :
                self .state .device_wipe_day =day 
                self .state .device_wipe_count =0 
            if self .state .device_wipe_count >=12 :
                log ('[设备] 24小时内已自动切换凭证 12 次，停止自动更换，请检查网络或设备',min_interval =60.0 )
                return False 
            self .state .last_device_wipe_at =now 
            self .state .device_wipe_day =day 
            self .state .device_wipe_count +=1 
            wipe_no =self .state .device_wipe_count 
        # 当前主凭证（slot0）刚报 400，先标记它在 TTL 内不再尝试。
        self ._cred_bad_until [0 ]=now +1800.0 
        # 依次尝试各槽：先跳过 TTL 内已确认失效的；全部失效时清空 TTL 再轮一遍，
        # 这样上游恢复后还能重新用回旧凭证，而不是永久卡死。
        for attempt in range (2 ):
            for slot in (1 ,2 ,3 ,0 ):
                if now <self ._cred_bad_until .get (slot ,0.0 ):
                    continue 
                if self ._try_activate_credential (slot ):
                    log (f'[设备] 检测到 400 ({reason })，已自动切换到可用凭证 (今日第 {wipe_no } 次)')
                    return True 
                self ._cred_bad_until [slot ]=now_f64 ()+1800.0 
            if attempt ==0 :
                self ._cred_bad_until .clear ()
        log ('[设备] 全部内置凭证均验证失败，暂保留现状并走 1080p 回退 (原因: %s)'%(reason [:80] ),min_interval =60.0 )
        return False 
    def get_slot_for_channel (self ,channel :str )->int :
        return 0 
    def ensure_slot_session (self ,slot :int )->AppSession :
        with self .state_lock :
            sess =self .state .sessions .get (slot )
            if sess is not None and self .app_session_fresh (sess ):
                rem =self .app_session_ttl_remaining (sess )
                if rem is None or rem >300.0 :
                    return sess 
        self .control_lock .acquire ()
        try :
            with self .state_lock :
                sess =self .state .sessions .get (slot )
                if sess is not None and self .app_session_fresh (sess ):
                    rem =self .app_session_ttl_remaining (sess )
                    if rem is None or rem >300.0 :
                        return sess 
            with self .state_lock :
                self .state .session_generation +=1 
                gen =self .state .session_generation 
            target_json =self .slot_device_json_path (slot )
        finally :
            self .control_lock .release ()
        sess =self .bootstrap_session (gen ,save_to_disk =True ,fast =True ,device_json =target_json )
        self .control_lock .acquire ()
        try :
            with self .state_lock :
                cur =self .state .sessions .get (slot )
                if cur is None or not self .app_session_fresh (cur )or cur .generation <gen :
                    self .state .sessions [slot ]=sess 
                else :
                    sess =cur 
        finally :
            self .control_lock .release ()
        return sess 
    def record_recoverable_error (self ,reason :str )->bool :
        if not is_identity_recoverable_error (reason ):
            return False 
        threshold =int (self .args .identity_reset_error_threshold )
        if threshold ==0 :
            return False 
        with self .state_lock :
            if self .state .last_identity_reset_at >0.0 and now_f64 ()-self .state .last_identity_reset_at <float (self .args .identity_reset_cooldown ):
                return False 
            self .state .identity_reset_error_count =min (self .state .identity_reset_error_count +1 ,2 **31 -1 )
            should_reset =self .state .identity_reset_error_count >=threshold 
        try :
            self .write_meta ()
        except Exception :
            pass 
        return False 
    def clear_recoverable_error_count (self ):
        with self .state_lock :
            self .state .identity_reset_error_count =0 
    def is_channel_in_cooldown (self ,channel :str )->bool :
        with self .state_lock :
            fail =self .state .channel_failures .get (channel )
            if fail is None :
                return False 
            failed_at ,_ ,fail_count =fail 
            if fail_count <=1 :
                cooldown =15.0 
            elif fail_count ==2 :
                cooldown =60.0 
            else :
                cooldown =120.0 
            return (now_f64 ()-failed_at )<cooldown 
    def is_upgrade_blocked (self ,channel :str )->bool :
        """高码率刚在播放中失败过，退避期内不得再升档。凭证切换不影响本记录。"""
        with self .state_lock :
            rec =self ._upgrade_backoff .get (channel )
        if rec is None :
            return False 
        return now_f64 ()<rec [0]
    def note_upgrade_failure (self ,channel :str )->None :
        """高码率升档后播放失败：记录退避，连续失败越多、再次升档间隔越长。"""
        with self .state_lock :
            prev =self ._upgrade_backoff .get (channel )
            cnt =min ((prev [1 ]+1 )if prev else 1 ,6 )
            # 15min -> 30 -> 60 -> 120 -> 120 -> 120min。
            # 起步就给足：本机高码率地址约 60s 就过期，短退避只会反复
            # 升档->失败->降档，每次横跳都让播放器快进+卡住。
            hold =min (900.0 *(2 **(cnt -1 )),7200.0 )
            self ._upgrade_backoff [channel ]=(now_f64 ()+hold ,cnt )
        log (f'[{channel }] 高码率升档失败，{int (hold )}s 内不再自动升档 (连续第 {cnt } 次)',min_interval =5.0 )
    def clear_upgrade_backoff (self ,channel :str )->None :
        """用户主动切台后清除退避，让新频道重新获得高码率机会。"""
        with self .state_lock :
            self ._upgrade_backoff .pop (channel ,None )
    def get_channel_failure_info (self ,channel :str ):
        with self .state_lock :
            return self .state .channel_failures .get (channel )
    def clear_channel_cooldown (self ,channel :str ):
        with self .state_lock :
            self .state .channel_failures .pop (channel ,None )
    def ensure_channel (self ,channel :str ,force :bool =False )->ChannelEntry :
        now =now_f64 ()
        if not force :
            with self .state_lock :
                entry =self .state .cache .get (channel )
                if entry is not None :
                    if entry .fresh (now )and (not entry_missing_signed_playback_headers (entry )):
                        return entry 
                    if entry .stale_usable (now ,float (self .args .stale_while_refresh_ttl ))and (not entry_missing_signed_playback_headers (entry )):
                        retry_at =entry .last_refresh_failed_at +float (self .args .refresh_error_cooldown )
                        started =self .state .background_refreshing .get (channel )
                        should_refresh =now >=retry_at and (started is None or now -started >300.0 )
                        clone =entry 
                        if should_refresh :
                            self .state .background_refreshing [channel ]=now 
                            status ,reason =self .enqueue_background_refresh (channel )
                            if status =='rejected':
                                self .state .background_refreshing .pop (channel ,None )
                                e2 =self .state .cache .get (channel )
                                if e2 is not None :
                                    e2 .last_refresh_error =reason 
                                    e2 .last_refresh_failed_at =now 
                        return clone 
                fail =self .state .channel_failures .get (channel )
                if fail is not None :
                    failed_at ,err_msg ,fail_count =fail 
                    if fail_count <=1 :
                        cooldown =15.0 
                    elif fail_count ==2 :
                        cooldown =60.0 
                    else :
                        cooldown =120.0 
                    elapsed =now -failed_at 
                    if elapsed <cooldown :
                        raise YsptpError (f'channel {channel } in cooldown ({int (elapsed )}s/{int (cooldown )}s): {err_msg }')
        with self .control_lock :
            now =now_f64 ()
            if not force :
                with self .state_lock :
                    entry =self .state .cache .get (channel )
                    if entry is not None and entry .fresh (now )and (not entry_missing_signed_playback_headers (entry )):
                        return entry 
            try :
                entry =self .refresh_channel_controlled (channel )
            except YsptpError as err :
                err_text =str (err )
                if 'HTTP 400'in err_text and self .rotate_device_on_400 (channel +':'+err_text [:60 ]):
                    try :
                        entry =self .refresh_channel_controlled (channel )
                    except Exception :
                        pass 
                    else :
                        self .clear_recoverable_error_count ()
                        try :
                            self .write_meta ()
                        except Exception :
                            pass 
                        return entry 
                with self .state_lock :
                    self .state .last_error =err_text 
                    self .state .last_error_at =now_f64 ()
                    last_error =self .state .last_error 
                    last_error_at =self .state .last_error_at 
                    prev =self .state .channel_failures .get (channel )
                    fail_cnt =(prev [2 ]+1 )if prev else 1 
                    self .state .channel_failures [channel ]=(last_error_at ,last_error ,fail_cnt )
                    entry =self .state .cache .get (channel )
                    if entry is not None and entry .final_url and entry .stale_usable (last_error_at ,float (self .args .stale_while_refresh_ttl )):
                        entry .last_refresh_error =last_error 
                        entry .last_refresh_failed_at =last_error_at 
                        clone =entry 
                    else :
                        clone =None 
                did_reset =self .record_recoverable_error (err_text )
                if not did_reset :
                    try :
                        self .write_meta ()
                    except Exception :
                        pass 
                if did_reset or clone is None :
                    raise 
                return clone 
            self .clear_recoverable_error_count ()
            try :
                self .write_meta ()
            except Exception :
                pass 
            return entry 
    def refresh_channel_background (self ,channel :str )->bool :
        try :
            with self .control_lock :
                now =now_f64 ()
                with self .state_lock :
                    entry =self .state .cache .get (channel )
                    if (
                    entry is not None 
                    and entry .fresh (now )
                    and (entry .expires_at -now >180.0 )
                    and (not entry_missing_signed_playback_headers (entry ))
                    ):
                        return True 
                self .refresh_channel_controlled (channel )
                try :
                    self .write_meta ()
                except Exception :
                    pass 
            ok =True 
        except YsptpError as err :
            err_text =str (err )
            with self .state_lock :
                self .state .last_error =err_text 
                self .state .last_error_at =now_f64 ()
                last_error =self .state .last_error 
                last_error_at =self .state .last_error_at 
                prev =self .state .channel_failures .get (channel )
                fail_cnt =(prev [2 ]+1 )if prev else 1 
                self .state .channel_failures [channel ]=(last_error_at ,last_error ,fail_cnt )
                entry =self .state .cache .get (channel )
                if entry is not None :
                    entry .last_refresh_error =last_error 
                    entry .last_refresh_failed_at =last_error_at 
                if is_session_invalidating_error (err_text ):
                    self .state .app_session =None 
            did_reset =self .record_recoverable_error (err_text )
            if not did_reset :
                try :
                    self .write_meta ()
                except Exception :
                    pass 
            ok =False 
        with self .state_lock :
            self .state .background_refreshing .pop (channel ,None )
        return ok 
    def refresh_channel_controlled (self ,channel :str )->ChannelEntry :
        with self .state_lock :
            wait =float (self .args .refresh_interval )-(now_f64 ()-self .state .last_business_end_at )
        if wait >0.0 :
            time .sleep (wait )
        with self .state_lock :
            self .state .refreshing_channel =channel 
            self .state .generation +=1 
            generation =self .state .generation 
        log (f'[{channel }] 正在向央视频协议引擎请求直播源…',min_interval =10.0 )
        try :
            slot =self .get_slot_for_channel (channel )
            limit =int (getattr (self .args ,'links_per_device',6 ))
            app_session =self .ensure_slot_session (slot )
            if limit >0 and channel not in app_session .linked_channels and len (app_session .linked_channels )>=limit :
                self .evict_idle_links (app_session ,LINK_IDLE_TIMEOUT )
                if len (app_session .linked_channels )>=limit :
                    raise YsptpError (f'device link quota reached ({limit }), fallback to 1080p')
            live_id =channel_by_name (channel )
            if live_id is None :
                raise YsptpError (f'unknown channel {channel }')
            entry =self .resolve_channel_once (app_session ,channel ,live_id ,generation )
            app_session .linked_channels .add (channel )
        except YsptpError as err :
            with self .state_lock :
                self .state .last_business_end_at =now_f64 ()
                self .state .refreshing_channel =''
            raise 
        with self .state_lock :
            self .state .last_business_end_at =now_f64 ()
            self .state .refreshing_channel =''
            self .state .cache [channel ]=entry 
            self .state .playlist_cache .pop (channel ,None )
            self .state .channel_failures .pop (channel ,None )
            self .state .identity_reset_error_count =0 
            self .state .last_error =''
            if channel in ('cctv4k','cctv164k','cctv8k'):
                rate_label ='4K超高清 (36M超高码率)'if entry .rate =='36p'else ('4K (10M码率)'if entry .rate =='10p'else '4K超高清')
            elif entry .rate =='10p':
                rate_label ='高码率 (10M码率)'
            elif entry .rate =='36p':
                rate_label ='超高码率 (36M码率)'
            else :
                rate_label =entry .rate_name or entry .rate or '高码率'
            if channel in ('cctv4k','cctv164k','cctv8k')and '8K'in rate_label :
                rate_label ='4K超高清 (36M超高码率)'
            log (f'[{channel }] 直播源获取成功 (清晰度: {rate_label })',min_interval =10.0 )
        return entry 
    def new_ytpaddr_client (self )->HttpClient :
        return HttpClient (float (self .args .timeout ),bool (self .args .insecure_tls ))
    def bootstrap_session (self ,generation :int ,device_state :DeviceState |None =None ,save_to_disk :bool =True ,fast :bool =False ,device_json :str ='' )->AppSession :
        target_json =device_json or self .args .device_json 
        if device_state is None :
            device_state ,existed =load_device_state (target_json )
            if (not existed or device_state .registered_at <=0.0 )and save_to_disk :
                device_state =default_device_state ()
                device_state .updated_at =now_f64 ()
                try :
                    save_device_state (target_json ,device_state )
                except OSError :
                    pass 
        profile =device_state .profile 
        app_channel ='dangbei'
        version ='1.4.1'
        identity =build_identity (profile ,app_channel ,version )
        device_state .x_uid =identity .x_uid 
        client =self .new_ytpaddr_client ()
        app_start =self .app_start_flow (client ,profile ,identity ,app_channel ,version )
        session_key =app_start .session_key 
        try :
            cloud_guid =self .cloud_registration_flow (identity ,identity .x_uid )
        except YsptpError as reg_err :
            raise YsptpError (f'cloud device registration failed: {reg_err }')
        if not cloud_guid and device_state .cloud_guid :
            cloud_guid =device_state .cloud_guid 
        if not cloud_guid :
            raise YsptpError ('cloud device registration failed: empty guid, fallback to 1080p')
        now =now_f64 ()
        device_state .x_uid =identity .x_uid 
        device_state .updated_at =now 
        if cloud_guid :
            device_state .cloud_guid =cloud_guid 
            if device_state .registered_at <=0.0 :
                device_state .registered_at =now 
        if save_to_disk :
            try :
                save_device_state (target_json ,device_state )
            except OSError :
                pass 
        hb =self .heartbeat_flow (profile ,identity ,app_channel ,version ,cloud_guid )
        def _bg_telemetry ():
            try :
                self .collect_report (profile ,{'key':'app_start_d1','value':build_report_common_value (profile ,identity .x_uid ,app_channel ,version ,COLLECT_SDK_VERSION ,current_time_ms ())})
            except Exception :
                pass 
            try :
                self .dictionary_obtain (version )
            except Exception :
                pass 
            if cloud_guid :
                try :
                    self .device_info_report_flow (profile ,identity ,app_channel ,version ,cloud_guid )
                except Exception :
                    pass 
            try :
                self .index_flow (client ,identity ,app_channel )
            except Exception :
                pass 
            try :
                self .warmup_flow (client ,identity ,version )
            except Exception :
                pass 
        threading .Thread (target =_bg_telemetry ,daemon =True ,name ='telemetry-worker').start ()
        return AppSession (profile =profile ,identity =identity ,client =client ,session_key =session_key ,cloud_guid =cloud_guid ,version =version ,screen_param =device_state .screen_param ,cast_model =device_state .cast_model ,created_at =now_f64 (),generation =generation ,last_heartbeat_at =now_f64 (),heartbeat_count =1 ,last_heartbeat_result =hb ,last_heartbeat_error ='')
    def collect_report (self ,profile :DeviceProfile ,body :dict )->None :
        headers =build_collect_headers (profile )
        resp =self .generic_client .post_form (COLLECT_REPORT_URL ,headers ,[('info',json .dumps (body ,separators =(',',':'),ensure_ascii =False ,sort_keys =True ))])
        if not 200 <=resp .status <300 :
            raise YsptpError (f'collect report HTTP {http_status_text (resp .status ,resp .reason )}')
    def dictionary_obtain (self ,version :str )->None :
        with self .control_request_slot ('dictionary_obtain'):
            resp =self .generic_client .post_bytes (DICTIONARY_URL ,root_headers (version ),b'')
        if not 200 <=resp .status <300 :
            raise YsptpError (f'dictionary HTTP {http_status_text (resp .status ,resp .reason )}')
    def app_start_flow (self ,client :HttpClient ,profile :DeviceProfile ,identity :Identity ,app_channel :str ,version :str )->AppStartResult :
        last =''
        for attempt in range (1 ,3 ):
            if attempt >1 :
                time .sleep (float (attempt -1 ))
            with self .control_request_slot ('app_start'):
                token_time =current_time_ms ()
                xfp ,ts ,_day0 =compute_fingerprint (identity .x_uid ,token_time )
                identity .x_fingerprint =xfp 
                identity .fingerprint_timestamp_ms =ts 
                identity .headers ['X-Fingerprint']=xfp 
                body =build_app_start_body (profile ,identity .x_uid ,app_channel ,version ,current_time_ms ())
                payload =compact_json_bytes (body ,True )
                headers =fresh_headers (identity .headers ,'application/json','application/json',ts )
                headers ['UID']=''
                resp =client .post_bytes (APP_START_URL ,headers ,payload )
                status ,text ,value =response_json (resp )
                if 200 <=status <300 :
                    data =value .get ('data')if isinstance (value ,dict )else None 
                    encrypted =''
                    if isinstance (data ,dict ):
                        key_val =data .get ('key',data )
                        encrypted =key_val if isinstance (key_val ,str )else ''
                    elif isinstance (data ,str ):
                        encrypted =data 
                    if encrypted :
                        session_key =aes_gcm_decrypt_b64 (encrypted ,xfp [:32 ])
                        return AppStartResult (session_key =session_key )
                last =f'app/start HTTP {status }: {text [:300 ]}'
        raise YsptpError (last )
    def cloud_registration_flow (self ,identity :Identity ,cloud_device_id :str )->str :
        body ={'device_name':DEFAULT_DEVICE_NAME ,'device_id':rsa_encrypt_device_id (cloud_device_id )}
        with self .control_request_slot ('cloud_get'):
            resp =self .generic_client .post_json (CLOUD_GET_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
        _ ,_ ,value =response_json (resp )
        result =parse_result_code (value )
        if result ==RESULT_OK :
            return extract_guid (value )
        if result !=RESULT_NEEDS_REGISTER and result !=RESULT_GET_MISSING_OR_INVALID :
            return ''
        last_result =None 
        guid =''
        for _ in range (2 ):
            with self .control_request_slot ('cloud_register'):
                resp =self .generic_client .post_json (CLOUD_REGISTER_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
            _ ,_ ,value =response_json (resp )
            last_result =parse_result_code (value )
            guid =extract_guid (value )
            if guid or last_result !=RESULT_REGISTER_RETRY_LATER :
                break 
        if guid :
            return guid 
        if last_result in (RESULT_OK ,RESULT_REGISTERED_ELSEWHERE ,RESULT_GET_MISSING_OR_INVALID ):
            with self .control_request_slot ('cloud_get_after_register'):
                resp =self .generic_client .post_json (CLOUD_GET_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
            _ ,_ ,value =response_json (resp )
            return extract_guid (value )
        return ''
    def device_info_report_flow (self ,profile :DeviceProfile ,identity :Identity ,app_channel :str ,version :str ,cloud_guid :str )->None :
        with self .control_request_slot ('device_info_report'):
            value =build_report_common_value (profile ,identity .x_uid ,app_channel ,version ,'',current_time_ms ())
            sdk_int =infer_sdk_int (profile )
            system_info =infer_os_version (profile )
            if sdk_int :
                system_info =sdk_int if not system_info else f'{system_info }/{sdk_int }'
            value ['version']=version 
            value ['network_status']='WiFi'
            value ['device_info']=f'{profile .brand }-{profile .model }'
            value ['manufacturer']=profile .manufacturer 
            value ['cpu_info']=''
            value ['chip_info']=profile .hardware 
            value ['ram_info']=''
            value ['memory_info']=''
            value ['system_info']=system_info 
            value ['guid']=cloud_guid 
            body ={'key':'app_device_info','value':value }
            resp =self .generic_client .post_json (REPORT_SINGLE_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
            if not 200 <=resp .status <300 :
                raise YsptpError (f'device info HTTP {http_status_text (resp .status ,resp .reason )}')
    def heartbeat_flow (self ,profile :DeviceProfile ,identity :Identity ,app_channel :str ,version :str ,cloud_guid :str )->str :
        with self .control_request_slot ('heartbeat'):
            value =build_report_common_value (profile ,identity .x_uid ,app_channel ,version ,'',current_time_ms ())
            value ['network_type']='WiFi'
            value ['guid']=cloud_guid 
            value ['other']=''
            body ={'key':'app_heartbeat','value':value }
            resp =self .generic_client .post_json (REPORT_SINGLE_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
            status ,_text ,value =response_json (resp )
            if not 200 <=status <300 :
                raise YsptpError (f'heartbeat HTTP {status }')
            code =parse_result_code (value )
            return ''if code is None else str (code )
    def index_flow (self ,client :HttpClient ,identity :Identity ,app_channel :str )->None :
        body ={'channel':app_channel ,'source':'application'}
        with self .control_request_slot ('index'):
            resp =client .post_json (INDEX_URL ,fresh_headers (identity .headers ,'application/json','application/json',None ),body )
            if not 200 <=resp .status <300 :
                raise YsptpError (f'index HTTP {http_status_text (resp .status ,resp .reason )}')
    def warmup_flow (self ,client :HttpClient ,identity :Identity ,version :str )->None :
        appcommon =build_vdn_appcommon (version )
        with self .control_request_slot ('drm_config'):
            resp =client .post_form (DRM_CONFIG_URL ,fresh_headers (identity .headers ,'application/x-www-form-urlencoded',None ,None ),[('appcommon',appcommon )])
            if not 200 <=resp .status <300 :
                raise YsptpError (f'drm config HTTP {http_status_text (resp .status ,resp .reason )}')
        url =f'{VERSION_CONFIG_URL }?appcommon={form_urlencode_value (appcommon )}'
        with self .control_request_slot ('version_config'):
            headers =fresh_headers (identity .headers ,'',None ,None )
            headers .pop ('Content-Type',None )
            resp =client .get (url ,headers )
            if not 200 <=resp .status <300 :
                raise YsptpError (f'version config HTTP {http_status_text (resp .status ,resp .reason )}')
    def resolve_channel_once (self ,sess :AppSession ,channel :str ,live_id :str ,generation :int )->ChannelEntry :
        live01 =self .live_v1_01_flow (sess ,live_id )
        app_secret =self .live_v1_02_flow (sess )
        vdn =self .vdn_getstream_flow (sess .identity ,sess .version ,live01 .live_url ,app_secret )
        now =now_f64 ()
        playback_headers =default_cctv_playback_headers (sess .profile .android_id )
        playback_headers ['APPRANDOMSTR']=vdn .app_random_str 
        playback_headers ['APPSIGN']=vdn .app_sign 
        sess .linked_channels .add (channel )
        display_rate_name =live01 .rate_name or '高码率'
        if channel in ('cctv4k','cctv164k','cctv8k'):
            if '8K'in display_rate_name or display_rate_name in ('8K高清','8K超高清'):
                display_rate_name ='4K超高清'
        elif display_rate_name in ('8K高清','4K高清','8K超高清','4K超高清'):
            display_rate_name ='高码率'
        return ChannelEntry (channel =channel ,live_id =live_id ,final_url =vdn .final_url ,playback_headers =playback_headers ,android_id =sess .profile .android_id ,x_uid =sess .identity .x_uid ,rate =live01 .rate ,rate_name =display_rate_name ,raw_live_host =url_host (live01 .live_url ),final_host =url_host (vdn .final_url ),refreshed_at =now ,expires_at =now +float (self .args .cache_ttl ),generation =generation ,last_refresh_error ='',last_refresh_failed_at =0.0 ,session_generation =sess .generation )
    def live_v1_01_flow (self ,sess :AppSession ,live_id :str )->Live01Result :
        body ={'screenParam':sess .screen_param ,'rate':'','systemType':'ios','model':sess .cast_model ,'id':live_id ,'userId':DEFAULT_LIVE_USER_ID ,'clientSign':'cctvVideo','deviceId':{'serial':'','imei':'','android_id':''}}
        with self .control_request_slot ('live_v1_01'):
            resp =sess .client .post_json (LIVE_V1_01_URL ,fresh_headers (sess .identity .headers ,'application/json','application/json',None ),body )
        status ,text ,value =response_json (resp )
        if not 200 <=status <300 :
            raise YsptpError (f'live/v1/01 HTTP {status }: {text [:300 ]}')
        videos =None 
        if isinstance (value ,dict ):
            data =value .get ('data')
            if isinstance (data ,dict ):
                videos =data .get ('videoList')or data .get ('videos')
        if not isinstance (videos ,list ):
            raise YsptpError ('live/v1/01 missing videos')
        selected =None 
        fallback =None 
        for item in videos :
            if not isinstance (item ,dict ):
                continue 
            url =item .get ('url')
            if not isinstance (url ,str )or not url :
                continue 
            if fallback is None :
                fallback =item 
            if item .get ('rate')=='36p':
                selected =item 
                break 
        video =selected if selected is not None else fallback 
        if video is None :
            raise YsptpError ('live/v1/01 no usable URL')
        raw_url =video .get ('url','')
        if raw_url .startswith ('http://')or raw_url .startswith ('https://'):
            live_url =raw_url 
        else :
            live_url =aes_gcm_decrypt_b64 (raw_url ,sess .session_key )
        rate =video .get ('rate')
        rate_name =video .get ('rateName')
        return Live01Result (live_url =live_url ,rate =rate if isinstance (rate ,str )else '',rate_name =rate_name if isinstance (rate_name ,str )else '')
    def live_v1_02_flow (self ,sess :AppSession )->str :
        with self .control_request_slot ('live_v1_02'):
            encrypted_guid =aes_gcm_encrypt_b64 ('',sess .session_key )
            body ={'guid':encrypted_guid }
            resp =sess .client .post_json (LIVE_V1_02_URL ,fresh_headers (sess .identity .headers ,'application/json','application/json',None ),body )
        status ,text ,value =response_json (resp )
        if not 200 <=status <300 :
            raise YsptpError (f'live/v1/02 HTTP {status }: {text [:300 ]}')
        encrypted =None 
        if isinstance (value ,dict ):
            data =value .get ('data')
            if isinstance (data ,dict ):
                for key in ('appSecret','app_secret'):
                    v =data .get (key )
                    if isinstance (v ,str ):
                        encrypted =v 
                        break 
            if encrypted is None and isinstance (data ,str ):
                encrypted =data 
        if encrypted is None :
            raise YsptpError ('live/v1/02 missing appSecret')
        return aes_gcm_decrypt_b64 (encrypted ,sess .session_key )
    def vdn_getstream_flow (self ,identity :Identity ,version :str ,live_url :str ,app_secret :str )->VdnGetStreamResult :
        with self .control_request_slot ('vdn_getstream'):
            app_sign ,random_str =compute_vdn_code (app_secret ,None )
            headers =fresh_headers (identity .headers ,'application/x-www-form-urlencoded',None ,None )
            headers ['APPID']=AK 
            headers ['APPSIGN']=app_sign 
            headers ['APPRANDOMSTR']=random_str 
            appcommon =build_vdn_appcommon (version )
            resp =self .generic_client .post_form (VDN_GETSTREAM_URL ,headers ,[('appcommon',appcommon ),('url',live_url )])
        status ,text ,value =response_json (resp )
        if not 200 <=status <300 :
            raise YsptpError (f'VDN HTTP {status }: {text [:300 ]}')
        if isinstance (value ,dict ):
            succeed =value .get ('succeed')
            succeed_str =succeed .strip ('"')if isinstance (succeed ,str )else json .dumps (succeed ,separators =(',',':'),ensure_ascii =False ).strip ('"')if succeed is not None else ''
            if succeed_str =='1':
                url =value .get ('url')
                if isinstance (url ,str ):
                    return VdnGetStreamResult (final_url =url ,app_sign =app_sign ,app_random_str =random_str )
        raise YsptpError (f'VDN did not return final URL: {text [:400 ]}')
    def send_heartbeat (self )->None :
        if not self .control_lock .acquire (blocking =False ):
            return 
        try :
            with self .state_lock :
                slots =list (self .state .sessions .keys ())
            if not slots :
                return 
            for slot in slots :
                try :
                    with self .state_lock :
                        s_curr =self .state .sessions .get (slot )
                    if s_curr is None :
                        continue 
                    self .evict_idle_links (s_curr ,LINK_IDLE_TIMEOUT )
                    rem_ttl =self .app_session_ttl_remaining (s_curr )
                    if not self .app_session_fresh (s_curr )or (rem_ttl is not None and rem_ttl <=300.0 ):
                        s_curr =self .ensure_slot_session (slot )
                        continue 
                    with self .state_lock :
                        wait =float (self .args .refresh_interval )-(now_f64 ()-self .state .last_business_end_at )
                    if wait >0.0 :
                        time .sleep (wait )
                    code =self .heartbeat_flow (s_curr .profile ,s_curr .identity ,'dangbei',s_curr .version ,s_curr .cloud_guid )
                    with self .state_lock :
                        self .state .last_business_end_at =now_f64 ()
                        s_curr .last_heartbeat_at =now_f64 ()
                        s_curr .heartbeat_count +=1 
                        s_curr .last_heartbeat_result =code 
                        s_curr .last_heartbeat_error =''
                except YsptpError as err :
                    err_text =str (err )
                    with self .state_lock :
                        s_curr =self .state .sessions .get (slot )
                        if s_curr is not None :
                            s_curr .last_heartbeat_error =err_text 
                        self .state .last_error =f'heartbeat failed on slot {slot }: {err_text }'
                        self .state .last_error_at =now_f64 ()
                except Exception :
                    pass 
            set_resolver_ready (True )
        finally :
            self .control_lock .release ()
    def proxy_playlist_ts_urls (self ,playlist :str ,proxy_origin :str ,proxy_prefix =None )->str :
        origin =(proxy_prefix or proxy_origin ).rstrip ('/')
        proxy_query ='/proxy?ts='if proxy_prefix is not None else '/proxy.ts?='
        out =[]
        for line in _rs_lines (playlist ):
            stripped =line .strip ()
            if not stripped or stripped .startswith ('#'):
                out .append (line )
            elif is_ts_url (stripped ):
                encoded =base64 .urlsafe_b64encode (stripped .encode ('utf-8')).rstrip (b'=')
                out .append (f"{origin }{proxy_query }{encoded .decode ('ascii')}")
            else :
                out .append (line )
        return ''.join ((ln +'\n'for ln in out ))
    def playback_headers_for_ts_url (self ,real_url :str )->dict :
        try :
            parsed =urllib .parse .urlsplit (real_url )
        except ValueError as e :
            raise YsptpError (f'invalid proxy ts URL: {e }')
        host =parsed .hostname 
        if not host :
            raise YsptpError ('proxy ts URL missing host')
        ts_path =parsed .path 
        same_host_headers =None 
        with self .state_lock :
            for entry in self .state .cache .values ():
                if entry_missing_signed_playback_headers (entry ):
                    continue 
                entry_host =entry .final_host or url_host (entry .final_url )
                if entry_host .lower ()!=host .lower ():
                    continue 
                headers =cctv_playback_headers_for_entry (entry )
                if ts_path_matches_final_url (ts_path ,entry .final_url ):
                    return headers 
                if same_host_headers is None :
                    same_host_headers =headers 
        if same_host_headers is not None :
            return same_host_headers 
        # 上游现在会把大量卫视切到 hlsliveali/liveten 节点，而 bkliveinfo 取址
        # 只返回 UID（不再给 APPID/APPSIGN/APPRANDOMSTR），且 bk 频道不写 resolver.cache
        # （那是 JCE 路径专用），于是这里永远命中不了下面的缓存分支。旧逻辑直接抛
        # 500 -> /proxy.ts 转发分片失败 -> 卫视彻底打不开。
        # 实测这类节点的分片用 qqlive UA + live.cctv.cn Referer + UID 即可裸连取到
        # （与拉取 m3u8 同套头，已在本机/设备两端验证），故找不到缓存签名头时回退
        # 这套头继续转发，而不是直接抛 500 让整频道打不开。
        uid =current_cctv_android_id (self )
        return {'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*','UID':uid }
    def fetch_playlist (self ,entry :ChannelEntry ,proxy_origin :str ,proxy_prefix =None ):
        now =now_f64 ()
        with self .state_lock :
            probe =inspect_playlist_cache (self .state .playlist_cache .get (entry .channel ),entry ,proxy_origin ,proxy_prefix ,now )
            if probe .state =='hit':
                cached =self .state .playlist_cache [entry .channel ]
                return (cached .body ,cached .content_type ,probe )
        with self .playlist_locks_lock :
            lock =self .playlist_locks .get (entry .channel )
            if lock is None :
                lock =threading .Lock ()
                self .playlist_locks [entry .channel ]=lock 
        with lock :
            now =now_f64 ()
            with self .state_lock :
                probe =inspect_playlist_cache (self .state .playlist_cache .get (entry .channel ),entry ,proxy_origin ,proxy_prefix ,now )
                if probe .state =='hit':
                    cached =self .state .playlist_cache [entry .channel ]
                    return (cached .body ,cached .content_type ,probe )
                miss_probe =probe 
            playback_headers =cctv_playback_headers_for_entry (entry )
            try :
                status ,content_type ,text =fetch_playlist_http1 (entry .final_url ,playback_headers )
            except YsptpError as err :
                self .record_recoverable_error (str (err ))
                with self .state_lock :
                    cached =self .state .playlist_cache .get (entry .channel )
                stale_window =300.0 if _bk_soft_limited ()else 20.0 
                if cached and (now_f64 ()-cached .cached_at <stale_window ):
                    return (cached .body ,cached .content_type ,miss_probe )
                raise 
            if not 200 <=status <300 :
                err =YsptpError (f'upstream m3u8 HTTP {status }: {text [:300 ]}')
                self .record_recoverable_error (str (err ))
                if status in (401 ,403 ,451 ):
                    # 传入频道名：单频道被拒不进全局静默，由频道级冷却处理
                    _bk_note_soft_limit (entry .channel )
                with self .state_lock :
                    cached =self .state .playlist_cache .get (entry .channel )
                # 静默期内放宽陈旧列表的兜底窗口：正在看的频道不会因为
                # 取址被临时限制而立刻黑屏，等限制解除再拿新地址。
                stale_window =300.0 if _bk_soft_limited ()else 20.0 
                if cached and (now_f64 ()-cached .cached_at <stale_window ):
                    return (cached .body ,cached .content_type ,miss_probe )
                raise err 
            self .clear_recoverable_error_count ()
            _bk_clear_soft_limit ()
            body =self .proxy_playlist_ts_urls (text ,proxy_origin ,proxy_prefix )
            if float (self .args .playlist_cache_ttl )>0.0 :
                now =now_f64 ()
                cached =PlaylistCacheEntry (body =body ,content_type =content_type ,cached_at =now ,expires_at =now +float (self .args .playlist_cache_ttl ),final_url =entry .final_url ,android_id =entry .android_id ,proxy_origin =proxy_origin ,proxy_prefix =proxy_prefix or '')
                with self .state_lock :
                    self .state .playlist_cache [entry .channel ]=cached 
            return (body ,content_type ,miss_probe )
    def fetch_channel_playlist (self ,channel :str ,host_header :str ,proto :str ='http')->str :
        with self .state_lock :
            self .state .channel_last_access [channel ]=now_f64 ()
        if self .zap_debounced (channel ):
            # 用户真正切到这个频道：清掉上次留下的升档退避，给新频道一次
            # 高码率机会（退避期内只有主动切台才会重置，避免自动横跳）。
            self .clear_upgrade_backoff (channel )
            log (f'[{channel }] 换台防抖: 先出 1080p, 停留后自动升码率',min_interval =10.0 )
            return None 
        host =host_header .strip ()if host_header else f'localhost:{server_port }'
        scheme =proto if proto in ('http','https')else 'http'
        proxy_origin =f'{scheme }://{host }'
        entry =self .ensure_channel (channel )
        for attempt in range (2 ):
            try :
                body ,_content_type ,_probe =self .fetch_playlist (entry ,proxy_origin )
                self .clear_channel_cooldown (channel )
                return body 
            except YsptpError as e :
                err_str =str (e )
                is_expiry ='HTTP 403'in err_str or 'HTTP 404'in err_str or 'HTTP 401'in err_str or 'upstream m3u8'in err_str 
                if is_expiry and attempt ==0 :
                    log (f'[{channel }] 高码率播放地址已过期，正在极速重取新地址…',min_interval =4.0 )
                    with self .state_lock :
                        self .state .cache .pop (channel ,None )
                        self .state .playlist_cache .pop (channel ,None )
                    entry =self .ensure_channel (channel ,force =True )
                    continue 
                raise 
    def status_json (self )->dict :
        with self .state_lock :
            state_snapshot ={'refreshing_channel':self .state .refreshing_channel ,'last_business_end_at':self .state .last_business_end_at ,'last_error':self .state .last_error ,'identity_reset_error_count':self .state .identity_reset_error_count ,'identity_reset_count':self .state .identity_reset_count ,'last_identity_reset_at':self .state .last_identity_reset_at ,'last_identity_reset_reason':self .state .last_identity_reset_reason ,'ad_display':self .state .ad_display ,'generation':self .state .generation ,'session_generation':self .state .session_generation ,'cache':dict (self .state .cache ),'playlist_cache':dict (self .state .playlist_cache ),'background_refreshing':dict (self .state .background_refreshing ),'app_session':self .state .app_session }
        now =now_f64 ()
        if os .path .exists (self .args .device_json ):
            loaded ,existed =load_device_state (self .args .device_json )
            device_state ={'exists':existed ,'android_id':loaded .profile .android_id ,'mac':loaded .profile .mac ,'brand':loaded .profile .brand ,'model':loaded .profile .model ,'screen_param':loaded .screen_param ,'x_uid':loaded .x_uid ,'cloud_guid_present':bool (loaded .cloud_guid ),'registered_at':loaded .registered_at ,'updated_at':loaded .updated_at }
        else :
            device_state ={'exists':False }
        cache ={}
        for k ,v in state_snapshot ['cache'].items ():
            cache [k ]={'live_id':v .live_id ,'fresh':v .fresh (now ),'age_seconds':rust_round ((now -v .refreshed_at )*1000.0 )/1000.0 ,'expires_in_seconds':rust_round ((v .expires_at -now )*1000.0 )/1000.0 ,'rate':v .rate ,'rate_name':v .rate_name ,'final_host':v .final_host ,'generation':v .generation ,'session_generation':v .session_generation ,'last_refresh_error':v .last_refresh_error }
        playlist_cache ={}
        for k ,v in state_snapshot ['playlist_cache'].items ():
            playlist_cache [k ]={'fresh':now <v .expires_at ,'age_seconds':rust_round ((now -v .cached_at )*1000.0 )/1000.0 ,'expires_in_seconds':rust_round ((v .expires_at -now )*1000.0 )/1000.0 ,'bytes':len (v .body .encode ('utf-8')),'content_type':v .content_type ,'proxy_origin':v .proxy_origin ,'proxy_prefix':v .proxy_prefix }
        sess =state_snapshot ['app_session']
        if sess is not None :
            expires_in =float (self .args .session_ttl )-(now -sess .created_at )if float (self .args .session_ttl )>0.0 else None 
            app_session ={'active':True ,'generation':sess .generation ,'age_seconds':rust_round ((now -sess .created_at )*1000.0 )/1000.0 ,'fresh':self .app_session_fresh (sess ),'expires_in_seconds':expires_in ,'android_id':sess .profile .android_id ,'mac':sess .profile .mac ,'brand':sess .profile .brand ,'model':sess .profile .model ,'screen_param':sess .screen_param ,'cast_model':sess .cast_model ,'x_uid':sess .identity .x_uid ,'cloud_guid_present':bool (sess .cloud_guid ),'fingerprint_timestamp_ms':sess .identity .fingerprint_timestamp_ms ,'heartbeat_count':sess .heartbeat_count ,'last_heartbeat_age_seconds':rust_round ((now -sess .last_heartbeat_at )*1000.0 )/1000.0 ,'last_heartbeat_result':sess .last_heartbeat_result ,'last_heartbeat_error':sess .last_heartbeat_error }
        else :
            app_session ={'active':False ,'generation':state_snapshot ['session_generation']}
        rq =self .refresh_queue 
        with rq .cond :
            refresh_queue ={'limit':int (self .args .background_refresh_queue_limit ),'queued_depth':len (rq .queued ),'queued_channels':list (rq .queued ),'running_channel':rq .running_channel ,'running_age_seconds':rust_round ((now -rq .running_started_at )*1000.0 )/1000.0 if rq .running_started_at >0.0 else None ,'enqueued_total':rq .enqueued_total ,'dropped_total':rq .dropped_total ,'completed_total':rq .completed_total ,'failed_total':rq .failed_total ,'last_enqueued_age_seconds':rust_round ((now -rq .last_enqueued_at )*1000.0 )/1000.0 if rq .last_enqueued_at >0.0 else None ,'last_finished_age_seconds':rust_round ((now -rq .last_finished_at )*1000.0 )/1000.0 if rq .last_finished_at >0.0 else None ,'last_dropped_age_seconds':rust_round ((now -rq .last_dropped_at )*1000.0 )/1000.0 if rq .last_dropped_at >0.0 else None ,'last_drop_reason':rq .last_drop_reason }
        hq =self .http_queue 
        with hq .cond :
            http_queue ={'workers':max (1 ,int (self .args .http_workers )),'limit':int (self .args .http_queue_limit ),'queued_depth':len (hq .queued ),'active_workers':hq .active_workers ,'enqueued_total':hq .enqueued_total ,'rejected_total':hq .rejected_total ,'completed_total':hq .completed_total ,'panicked_total':hq .panicked_total ,'last_enqueued_age_seconds':rust_round ((now -hq .last_enqueued_at )*1000.0 )/1000.0 if hq .last_enqueued_at >0.0 else None ,'last_completed_age_seconds':rust_round ((now -hq .last_completed_at )*1000.0 )/1000.0 if hq .last_completed_at >0.0 else None ,'last_rejected_age_seconds':rust_round ((now -hq .last_rejected_at )*1000.0 )/1000.0 if hq .last_rejected_at >0.0 else None }
        return {'channels':[c for c ,_ in channels ()],'cache_ttl_seconds':float (self .args .cache_ttl ),'stale_while_refresh_ttl_seconds':float (self .args .stale_while_refresh_ttl ),'refresh_error_cooldown_seconds':float (self .args .refresh_error_cooldown ),'playlist_cache_ttl_seconds':float (self .args .playlist_cache_ttl ),'background_refresh_queue_limit':int (self .args .background_refresh_queue_limit ),'http_workers':max (1 ,int (self .args .http_workers )),'http_queue_limit':int (self .args .http_queue_limit ),'identity_reset_error_threshold':int (self .args .identity_reset_error_threshold ),'identity_reset_cooldown_seconds':float (self .args .identity_reset_cooldown ),'refresh_interval_seconds':float (self .args .refresh_interval ),'control_step_jitter_min_ms':int (self .args .control_step_jitter_min_ms ),'control_step_jitter_max_ms':int (self .args .control_step_jitter_max_ms ),'heartbeat_interval_seconds':float (self .args .heartbeat_interval ),'heartbeat_ttl_guard_seconds':float (self .args .heartbeat_ttl_guard ),'session_ttl_seconds':float (self .args .session_ttl ),'meta_json':self .args .meta_json ,'device_json':self .args .device_json ,'device_state':device_state ,'refreshing_channel':state_snapshot ['refreshing_channel'],'background_refreshing':list (state_snapshot ['background_refreshing'].keys ()),'background_refresh_queue':refresh_queue ,'http_queue':http_queue ,'generation':state_snapshot ['generation'],'app_session':app_session ,'last_business_end_at':state_snapshot ['last_business_end_at'],'last_error':state_snapshot ['last_error'],'identity_reset_error_count':state_snapshot ['identity_reset_error_count'],'identity_reset_count':state_snapshot ['identity_reset_count'],'last_identity_reset_at':state_snapshot ['last_identity_reset_at'],'last_identity_reset_reason':state_snapshot ['last_identity_reset_reason'],'ad_display':state_snapshot ['ad_display'],'device_profile_pool_size':len (DEVICE_PROFILE_POOL ),'cache':cache ,'playlist_cache':playlist_cache }
    def write_meta (self )->None :
        try :
            payload =self .status_json ()
            with self .state_lock :
                cache_detail ={k :dataclasses .asdict (v )for k ,v in self .state .cache .items ()}
            payload ['cache_detail']=cache_detail 
            payload ['session_detail_note']='Session secrets are intentionally not persisted for reuse; Python process keeps live session in memory only.'
            payload ['device_state_note']='Randomized TV device identity is persisted in device-state-rs.json after cloud registration succeeds; a new identity reset creates a new profile and MAC.'
            parent =os .path .dirname (os .path .abspath (self .args .meta_json ))
            if parent :
                os .makedirs (parent ,exist_ok =True )
            tmp_path =self .args .meta_json +f'.tmp.{os .getpid ()}'
            with open (tmp_path ,'w',encoding ='utf-8')as f :
                f .write (json .dumps (payload ,indent =2 ,ensure_ascii =False ,sort_keys =True )+'\n')
                f .flush ()
                os .fsync (f .fileno ())
            os .replace (tmp_path ,self .args .meta_json )
        except Exception :
            try :
                if 'tmp_path'in locals ()and os .path .exists (tmp_path ):
                    os .remove (tmp_path )
            except OSError :
                pass 
def load_cache (path :str )->dict :
    try :
        with open (path ,encoding ='utf-8')as f :
            value =json .load (f )
    except (OSError ,ValueError ):
        return {}
    detail =value .get ('cache_detail')if isinstance (value ,dict )else None 
    if not isinstance (detail ,dict ):
        return {}
    try :
        return {k :ChannelEntry .from_dict (v )for k ,v in detail .items ()if isinstance (v ,dict )}
    except (ValueError ,TypeError ):
        return {}
def _playback_request_headers (playback_headers :dict ,extra :dict |None =None )->dict :
    headers ={}
    for key in ('UID','APPID','APPRANDOMSTR','Referer','User-Agent','APPSIGN'):
        value =playback_headers .get (key )
        if value is not None and str (value ).strip ():
            headers [key ]=header_value_clean (str (value ))
    headers ['Accept']='*/*'
    headers ['Accept-Encoding']='identity'
    headers ['Connection']='close'
    if extra :
        headers .update (extra )
    return headers 
def highest_muxed_variant(playlist):
    lines = [s.strip() for s in playlist.splitlines() if s.strip()]
    if any(s.startswith('#EXT-X-MEDIA:') and 'URI="' in s for s in lines):
        return None
    variants = []
    for tag, uri in zip(lines, lines[1:]):
        if tag.startswith('#EXT-X-STREAM-INF:') and not uri.startswith('#'):
            bandwidth = re.search(r'(?:^|,)BANDWIDTH=(\d+)(?:,|$)', tag.partition(':')[2])
            variants.append((int(bandwidth[1]) if bandwidth else 0, uri))
    return max(variants, key=lambda item: item[0])[1] if variants else None


def fetch_playlist_http1 (final_url :str ,playback_headers :dict ):
    current_url =final_url 
    variant_request = False
    original_origin = urllib.parse.urlsplit(final_url)[:2]
    for _ in range (4 ):
        try :
            parts =urllib .parse .urlsplit (current_url )
        except ValueError as e :
            raise YsptpError (f'invalid final URL: {e }')
        if parts .scheme not in ('http','https'):
            raise YsptpError (f'manual playlist fetch currently expects http or https URL, got {parts .scheme }')
        if variant_request and parts[:2] != original_origin and not _is_safe_engine_proxy_url(current_url):
            raise YsptpError('unexpected variant playlist host')
        host =parts .hostname 
        if not host :
            raise YsptpError ('final URL missing host')
        is_https =(parts .scheme =='https')
        port =parts .port or (443 if is_https else 80 )
        host_header =f'{host }:{parts .port }'if parts .port else host 
        target =parts .path or '/'
        if parts .query :
            target +='?'+parts .query 
        headers =_playback_request_headers (playback_headers )
        if variant_request and parts[:2] != original_origin:
            headers = {k: v for k, v in headers.items() if k in ('Accept', 'Accept-Encoding', 'Connection', 'User-Agent')}
        headers ['Host']=host_header 
        java_raw =None 
        if _java_http () is not None :
            # 设备源（高码率/4K）必须走系统 TLS：Python OpenSSL 指纹在盒子上被 CDN
            # 判脚本稳定 403，走 http.client 等于必失败。
            java_raw =_java_fetch_raw (current_url ,headers ,20.0 )
        if java_raw is not None and java_raw [0 ]>0 :
            status ,_jct ,_jtext ,_jfinal =java_raw 
            loc =None 
            content_type =_jct or 'application/vnd.apple.mpegurl'
            body =_jtext .encode ('utf-8')
            if _jfinal :
                current_url =_jfinal 
        else :
            # 桌面环境（无系统栈）或系统栈网络层失败时，回落 Python 直连一次
            if is_https :
                conn =http .client .HTTPSConnection (host ,port ,timeout =20 ,context =ssl .create_default_context ())
            else :
                conn =http .client .HTTPConnection (host ,port ,timeout =20 )
            try :
                try :
                    conn .request ('GET',target ,headers =headers )
                    resp =conn .getresponse ()
                except Exception as e :
                    raise YsptpError (_normalize_network_error (e ))
                status =resp .status 
                loc =resp .getheader ('Location')
                content_type =resp .getheader ('Content-Type')or 'application/vnd.apple.mpegurl'
                try :
                    body =resp .read ()
                except Exception as e :
                    raise YsptpError (_normalize_network_error (e ))
            finally :
                conn .close ()
        if status in (301 ,302 ,303 ,307 ,308 )and loc :
            current_url =urllib .parse .urljoin (current_url ,loc )
            continue 
        text = body.decode('utf-8', errors='replace')
        if 200 <= status < 300:
            if '#EXT-X-STREAM-INF:' in text:
                variant = highest_muxed_variant(text)
                child = urllib.parse.urljoin(current_url, variant) if variant else ''
                if child and (urllib.parse.urlsplit(child)[:2] == parts[:2] or _is_safe_engine_proxy_url(child)):
                    current_url = child
                    variant_request = True
                    continue
            text = rewrite_playlist_urls(text, current_url)
        return status, content_type, text
    raise YsptpError ('too many redirects or nested variants fetching playlist')
def query_param (url :str ,name :str ):
    if '?'not in url :
        return None 
    _ ,query =url .split ('?',1 )
    for pair in query .split ('&'):
        key ,_ ,value =pair .partition ('=')
        if key ==name :
            return value 
    return None 
# 记录 https 分片曾因反爬被拒的 host：命中后该 host 的分片先走 http，
# 省掉一次无效往返（一次 403 就是一次无效上游请求，也会累积风控计数）。
# 但这里只能存「带过期的短期记忆」：CDN 策略会变，有的节点后来只接受 https，
# 若永久记住 http 可用就会把该频道彻底卡死——实际踩过：前一天记下 http 可用，
# 第二天 http 全 403、https 反而 200，表现为卫视全部播不了且重启无效。
_TS_HTTPS_BLOCKED ={}          # host -> 记忆到期时间戳
_TS_HTTPS_TTL =1800.0          # 30 分钟后重新尝试 https
# 分片成功组合的地址族记忆（host -> (family, 到期时间戳)）。
# 上游把播放签权绑定到源地址族：同一 host 常常 v6 一律 403、v4 正常（或反之），
# 且这种绑定持续稳定。没有记忆时每个分片都要先按默认族白撞一次 403 再切换
# （一次 403 一次无效往返，还拉长分片转发耗时造成周期性卡顿），记下成功族
# 后续分片直接按它优先。同样带 TTL：策略翻转时靠失败自动重学。
_TS_FAM_PREF ={}               # host -> (family, expire_ts)
_TS_FAM_TTL =1800.0
_TS_BLOCKED_PATH =['']
_TS_BLOCKED_SAVED =[{}]
def _ts_blocked_load ():
    path =_TS_BLOCKED_PATH [0 ]
    if not path :
        return 
    now =time .time ()
    try :
        with open (path ,'r',encoding ='utf-8')as f :
            for line in f :
                parts =line .strip ().split ()
                if not parts :
                    continue 
                h =parts [0 ]
                try :
                    exp =float (parts [1 ])if len (parts )>1 else now +_TS_HTTPS_TTL 
                except ValueError :
                    exp =now +_TS_HTTPS_TTL 
                if exp >now :
                    _TS_HTTPS_BLOCKED [h ]=exp 
        _TS_BLOCKED_SAVED [0 ]=dict (_TS_HTTPS_BLOCKED )
    except Exception :
        pass 
def _ts_blocked_persist ():
    path =_TS_BLOCKED_PATH [0 ]
    if not path :
        return 
    now =time .time ()
    alive ={h :t for h ,t in _TS_HTTPS_BLOCKED .items ()if t >now }
    if alive ==_TS_BLOCKED_SAVED [0 ]:
        return 
    try :
        with open (path ,'w',encoding ='utf-8')as f :
            f .write ('\n'.join (f'{h}\t{t:.0f}'for h ,t in sorted (alive .items ())))
        _TS_BLOCKED_SAVED [0 ]=alive 
    except Exception :
        pass 
def proxy_ts_token (url :str ):
    if '?'not in url :
        return None 
    _ ,query =url .split ('?',1 )
    if query .startswith ('='):
        token =query [1 :]
        return token or None 
    token =query_param (url ,'ts')
    if token :
        return token 
    token =query_param (url ,'url')
    if token :
        return token 
    if query and '='not in query :
        return query 
    return None 
def _seg_stable_key (real_url :str )->str :
    """分片稳定缓存键：上游每次刷新会给同一分片换签名 URL（实测同一路径
    每轮 query 全变），按完整 URL 做缓存键必然 miss，同一片内容被反复
    拉取——既拖慢播放又加深上游限流。分片路径（含文件名序号）在会话内
    是内容稳定标识（官方 v20261203 stable segment key 同款思路）；
    拿不到稳定路径时退回完整 URL。键带 hostname 防跨频道/节点串味。"""
    try :
        _p =urllib .parse .urlsplit (real_url )
        _m =re .search (r'/([^/?#]+\.ts)$',_p .path ,re .IGNORECASE )
        if _m :
            return (_p .hostname or '')+'/'+_m .group (1 )
    except Exception :
        pass 
    return real_url 
def decode_proxy_ts_url (token :str )->str :
    padded =token +'='*(-len (token )%4 )
    try :
        raw =base64 .urlsafe_b64decode (padded .encode ('ascii'))
    except (binascii .Error ,ValueError )as e :
        raise YsptpError (f'invalid proxy ts token: {e }')
    try :
        value =raw .decode ('utf-8')
    except UnicodeDecodeError as e :
        raise YsptpError (f'proxy ts token is not UTF-8: {e }')
    try :
        parsed =urllib .parse .urlsplit (value )
    except ValueError as e :
        raise YsptpError (f'proxy ts token is not a URL: {e }')
    if parsed .scheme not in ('http','https'):
        raise YsptpError (f'proxy ts currently requires http or https URL, got {parsed .scheme }')
    if not parsed .path .lower ().endswith ('.ts'):
        raise YsptpError ('proxy ts URL is not a .ts segment')
    return value 
def current_cctv_android_id (resolver :Resolver )->str :
    if os .path .exists (resolver .args .device_json ):
        loaded ,_ =load_device_state (resolver .args .device_json )
        if loaded .profile .android_id :
            return loaded .profile .android_id 
    with resolver .state_lock :
        sess =resolver .state .app_session 
        if sess is not None and sess .profile .android_id :
            return sess .profile .android_id 
        for entry in resolver .state .cache .values ():
            if entry .android_id :
                return entry .android_id 
    raise YsptpError ('missing cctv android_id')
def resolve_paths (args :argparse .Namespace )->None :
    d =binary_dir ()
    if not args .meta_json .strip ():
        args .meta_json =os .path .join (d ,'proxy-cache-state-rs.json')
    if not args .device_json .strip ():
        args .device_json =os .path .join (d ,'device-state-rs.json')
class W :
    def __init__ (self ):
        self .b =bytearray ()
    def head (self ,typ ,tag ):
        if tag <15 :
            self .b .append ((tag &15 )<<4 |typ &15 )
        else :
            self .b .append (240 |typ &15 )
            self .b .append (tag )
    def byte (self ,v ,tag ):
        v =int (v )
        if v ==0 :
            self .head (12 ,tag )
        else :
            self .head (0 ,tag )
            self .b +=struct .pack ('>b',v )
    def short (self ,v ,tag ):
        v =int (v )
        if -128 <=v <=127 :
            self .byte (v ,tag )
        else :
            self .head (1 ,tag )
            self .b +=struct .pack ('>h',v )
    def int (self ,v ,tag ):
        v =int (v )
        if -32768 <=v <=32767 :
            self .short (v ,tag )
        else :
            self .head (2 ,tag )
            self .b +=struct .pack ('>i',v )
    def long (self ,v ,tag ):
        v =int (v )
        if -2147483648 <=v <=2147483647 :
            self .int (v ,tag )
        else :
            self .head (3 ,tag )
            self .b +=struct .pack ('>q',v )
    def float (self ,v ,tag ):
        self .head (4 ,tag )
        self .b +=struct .pack ('>f',float (v ))
    def double (self ,v ,tag ):
        self .head (5 ,tag )
        self .b +=struct .pack ('>d',float (v ))
    def string (self ,s ,tag ):
        if s is None :
            return 
        data =str (s ).encode ('utf-8')
        if len (data )>255 :
            self .head (7 ,tag )
            self .b +=struct .pack ('>i',len (data ))
            self .b +=data 
        else :
            self .head (6 ,tag )
            self .b .append (len (data ))
            self .b +=data 
    def bytes (self ,data ,tag ):
        data =bytes (data )
        self .head (13 ,tag )
        self .head (0 ,0 )
        self .int (len (data ),0 )
        self .b +=data 
    def struct (self ,fn ,tag ):
        self .head (10 ,tag )
        fn (self )
        self .head (11 ,0 )
    def list (self ,items ,tag ,wf ):
        self .head (9 ,tag )
        self .int (len (items ),0 )
        if wf is not None :
            for item in items :
                wf (self ,item )
    def out (self ):
        return bytes (self .b )
class R :
    def __init__ (self ,data ):
        self .d =memoryview (data )
        self .p =0 
    def rem (self ):
        return len (self .d )-self .p 
    def get (self ,n ):
        if self .p +n >len (self .d ):
            raise EOFError 
        b =self .d [self .p :self .p +n ].tobytes ()
        self .p +=n 
        return b 
    def u8 (self ):
        return self .get (1 )[0 ]
    def head (self ):
        b =self .u8 ()
        typ =b &15 
        tag =(b &240 )>>4 
        if tag ==15 :
            tag =self .u8 ()
        return (typ ,tag )
    def value (self ,typ ):
        if typ ==0 :
            return struct .unpack ('>b',self .get (1 ))[0 ]
        if typ ==1 :
            return struct .unpack ('>h',self .get (2 ))[0 ]
        if typ ==2 :
            return struct .unpack ('>i',self .get (4 ))[0 ]
        if typ ==3 :
            return struct .unpack ('>q',self .get (8 ))[0 ]
        if typ ==4 :
            return struct .unpack ('>f',self .get (4 ))[0 ]
        if typ ==5 :
            return struct .unpack ('>d',self .get (8 ))[0 ]
        if typ ==6 :
            n =self .u8 ()
            return self .get (n ).decode ('utf-8','replace')
        if typ ==7 :
            n =struct .unpack ('>i',self .get (4 ))[0 ]
            return self .get (n ).decode ('utf-8','replace')
        if typ ==8 :
            n =self ._int ()
            return {self ._fv ():self ._fv ()for _ in range (n )}
        if typ ==9 :
            n =self ._int ()
            return [self ._fv ()for _ in range (n )]
        if typ ==10 :
            return self .struct ()
        if typ ==11 :
            return None 
        if typ ==12 :
            return 0 
        if typ ==13 :
            t ,_ =self .head ()
            n =self ._int ()
            return self .get (n )
        raise ValueError ('type %d'%typ )
    def _fv (self ):
        t ,_ =self .head ()
        return self .value (t )
    def _int (self ):
        t ,_ =self .head ()
        return int (self .value (t ))
    def struct (self ):
        m ={}
        while self .rem ()>0 :
            t ,tag =self .head ()
            if t ==11 :
                break 
            m [tag ]=self .value (t )
        return m 
VER_NAME ,VER_CODE =('3.5.8.23890','23890')
QMF_CLIENT_VER =302070
APP_ID ,QMF_APP_ID ,QMF_PLATFORM ,BIZ_ID =('1200013',10012 ,1 ,0 )
CHAN_ID ='50001'
JCE_COOLDOWN_SEC =10.25
JCE_LIVE_PAST_SEC =120
JCE_LIVE_FUTURE_SEC =900
JCE_LIVE_SOFT_TTL_SEC =810
JCE_LIVE_HARD_TTL_SEC =885
JCE_CATCHUP_CACHE_TTL =60.0
JCE_CATCHUP_CACHE_MAX =128
_JCE_HEX32_RE =re .compile (r'^[0-9a-f]{32}$',re .IGNORECASE )
_JCE_HEX36_RE =re .compile (r'^[0-9a-f]{36}$',re .IGNORECASE )
_JCE_UUID4_RE =re .compile (r'^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$',re .IGNORECASE )
_JCE_PRIMARY_CDN_RE =re .compile (r'^(https?://)tlivecloud-playback-cdn(\.ysp\.cctv\.cn(?=[/?#]|$))',re .IGNORECASE )
# tlivecloud 直播分片死亡窗口：实测部分环境（模拟器无设备 guid、或该 host 被
# 上游限制）下，直播列表 200 能拿到，但其 tlivecloud-playback-cdn 分片四组合
# 全 403，而时移路由的分片正常——表现为「列表就绪却永远播不出」。分片转发层
# 发现该 host 全组合 403 即写入窗口期；bk_refresh 在窗口内跳过引用该 host 的
# 直播列表、直接走时移直播（与「直播地址被拒」同款回退）；设备协议未就绪时
# JCE 1080p 路由也直接抛错触发 bkliveinfo 兜底。TTL 到期自动回到原路由：
# 上游恢复则无缝回归，仍 403 则重新记窗。
_TLIVECLOUD_TS_DEAD_UNTIL =0.0 
_TLIVECLOUD_TS_DEAD_TTL =600.0 

def default_jce_identity ()->dict :
    return {
        'schema_version':1 ,
        'guid':random_hex_string (32 ).lower (),
        'tag20':str (uuid .uuid4 ()).upper (),
        'tag29':random_hex_string (36 ).lower (),
    }

def _is_valid_jce_identity (d )->bool :
    return (
        isinstance (d ,dict )
        and isinstance (d .get ('guid'),str )and bool (_JCE_HEX32_RE .match (d ['guid']))
        and isinstance (d .get ('tag20'),str )and bool (_JCE_UUID4_RE .match (d ['tag20']))
        and isinstance (d .get ('tag29'),str )and bool (_JCE_HEX36_RE .match (d ['tag29']))
    )

_jce_identity_lock =threading .Lock ()
_jce_identity :dict =default_jce_identity ()
GUID =_jce_identity ['guid']

def get_jce_identity ()->dict :
    with _jce_identity_lock :
        return dict (_jce_identity )

def init_jce_identity (data_dir :str )->tuple [dict ,bool ]:
    global _jce_identity ,GUID
    state_path =os .path .join (data_dir ,'jce-state.json')if data_dir else ''
    loaded =None
    from_disk =False
    if state_path :
        try :
            with open (state_path ,'r',encoding ='utf-8')as f :
                raw =json .loads (f .read ())
            if _is_valid_jce_identity (raw ):
                loaded ={
                    'schema_version':1 ,
                    'guid':raw ['guid'].lower (),
                    'tag20':raw ['tag20'].upper (),
                    'tag29':raw ['tag29'].lower (),
                }
                from_disk =True
        except (OSError ,ValueError ,TypeError ):
            loaded =None
    if loaded is None :
        loaded =default_jce_identity ()
        if state_path :
            tmp_path =state_path +f'.tmp.{os .getpid ()}'
            try :
                parent =os .path .dirname (os .path .abspath (state_path ))
                if parent :
                    os .makedirs (parent ,exist_ok =True )
                with open (tmp_path ,'w',encoding ='utf-8')as f :
                    f .write (json .dumps (loaded ,indent =2 ,ensure_ascii =False ,sort_keys =True )+'\n')
                    f .flush ()
                    os .fsync (f .fileno ())
                os .replace (tmp_path ,state_path )
            except OSError :
                try :
                    if os .path .exists (tmp_path ):
                        os .remove (tmp_path )
                except OSError :
                    pass
    with _jce_identity_lock :
        _jce_identity =loaded
        GUID =loaded ['guid']
    return dict (loaded ),from_disk

def _is_socket_closed (sock )->bool :
    if sock is None :
        return True
    try :
        fd =sock .fileno ()
        if fd <0 :
            return True
        rlist ,_ ,_ =select .select ([sock ],[],[],0.0 )
        if not rlist :
            return False
        flags =socket .MSG_PEEK |getattr (socket ,'MSG_DONTWAIT',0 )
        data =sock .recv (1 ,flags )
        return len (data )==0
    except BlockingIOError :
        return False
    except (ConnectionError ,OSError ,ValueError ):
        return True

class JceClientDisconnected (RuntimeError ):
    pass

class _JceWaiter :
    __slots__ =('seq','is_foreground','cancel_check','granted','cancelled')
    def __init__ (self ,seq :int ,is_foreground :bool ,cancel_check ):
        self .seq =seq
        self .is_foreground =is_foreground
        self .cancel_check =cancel_check
        self .granted =False
        self .cancelled =False

class JceSignGate :
    def __init__ (self ,cooldown_sec :float =JCE_COOLDOWN_SEC ,min_pacing_sec :float =0.75 ):
        self .cooldown_sec =cooldown_sec
        self .min_pacing_sec =min_pacing_sec
        self .cond =threading .Condition ()
        self .in_flight =False
        self .last_request_at =0.0
        self .last_success_at =0.0
        self .seq_counter =0
        self .waiters :list [_JceWaiter ]=[]

    def cooldown_remaining (self ,now :float |None =None )->float :
        t =time .monotonic ()if now is None else now
        if self .last_success_at <=0.0 :
            return 0.0
        return max (0.0 ,self .cooldown_sec -(t -self .last_success_at ))

    def _ready_delay (self ,now :float )->float :
        cd =self .cooldown_remaining (now )
        pace =0.0 if self .last_request_at <=0.0 else max (0.0 ,self .min_pacing_sec -(now -self .last_request_at ))
        return max (cd ,pace )

    def _prune_cancelled_locked (self )->None :
        alive =[]
        for w in self .waiters :
            if w .cancel_check is not None and w .cancel_check ():
                w .cancelled =True
            else :
                alive .append (w )
        self .waiters =alive

    def _pick_best_locked (self )->_JceWaiter |None :
        self ._prune_cancelled_locked ()
        if not self .waiters :
            return None
        # Foreground zaps always beat background 14m renewals; among foreground zaps, LIFO (latest channel) wins!
        return max (self .waiters ,key =lambda w :(1 if w .is_foreground else 0 ,w .seq ))

    def acquire (self ,*,is_foreground :bool =True ,cancel_check =None )->None :
        with self .cond :
            if cancel_check is not None and cancel_check ():
                raise JceClientDisconnected ('client disconnected before JCE gate')
            now =time .monotonic ()
            if not self .in_flight and not self .waiters and self ._ready_delay (now )<=0.0 :
                self .in_flight =True
                return
            self .seq_counter +=1
            waiter =_JceWaiter (self .seq_counter ,is_foreground ,cancel_check )
            self .waiters .append (waiter )
            try :
                while True :
                    if waiter .cancelled or (cancel_check is not None and cancel_check ()):
                        waiter .cancelled =True
                        raise JceClientDisconnected ('client disconnected while waiting for JCE gate')
                    now =time .monotonic ()
                    delay =self ._ready_delay (now )
                    best =self ._pick_best_locked ()
                    if not self .in_flight and delay <=0.0 and best is waiter :
                        self .waiters .remove (waiter )
                        waiter .granted =True
                        self .in_flight =True
                        return
                    wait_slice =0.2 if delay <=0.0 or self .in_flight else min (0.2 ,delay )
                    self .cond .wait (timeout =max (0.02 ,wait_slice ))
            finally :
                if not waiter .granted and waiter in self .waiters :
                    self .waiters .remove (waiter )
                    self .cond .notify_all ()

    def sleep_in_flight (self ,seconds :float ,cancel_check =None )->None :
        deadline =time .monotonic ()+max (0.0 ,seconds )
        with self .cond :
            while True :
                if cancel_check is not None and cancel_check ():
                    raise JceClientDisconnected ('client disconnected during JCE retry backoff')
                rem =deadline -time .monotonic ()
                if rem <=0.0 :
                    return
                self .cond .wait (timeout =min (0.2 ,rem ))

    def release (self ,*,succeeded :bool =False ,rate_limited :bool =False )->None :
        with self .cond :
            now =time .monotonic ()
            self .last_request_at =now
            if succeeded or rate_limited :
                self .last_success_at =now
            self .in_flight =False
            self ._prune_cancelled_locked ()
            self .cond .notify_all ()

    def stats (self )->dict :
        with self .cond :
            return {
                'in_flight':self .in_flight ,
                'waiting':len (self .waiters ),
                'cooldown_rem_ms':int (round (self .cooldown_remaining ()*1000.0 )),
            }

global_jce_gate =JceSignGate ()

def _qua (w ,id_obj :dict |None =None ):
    ident =id_obj or get_jce_identity ()
    w .string (VER_NAME ,0 )
    w .string (VER_CODE ,1 )
    w .int (1125 ,2 )
    w .int (2436 ,3 )
    w .int (5 ,4 )
    w .string ('sysver=ios27.2&device=iPhone&modify_time=&lang=zh_CN',5 )
    w .int (1 ,6 )
    w .int (0 ,7 )
    w .int (0 ,8 )
    w .string (CHAN_ID ,9 )
    for i in range (10 ,15 ):
        w .string ('',i )
    w .struct (lambda ww :(ww .int (0 ,0 ),ww .byte (0 ,1 ),ww .string ('',2 )),15 )
    w .string (ident ['tag20'],16 )
    w .string ('',17 )
    w .string ('',18 )
    w .string (ident ['tag20'],20 )
    w .string ('Unknown iPhone',21 )
    w .int (1 ,22 )
    w .int (0 ,23 )
    w .int (1 ,24 )
    w .int (0 ,25 )
    w .int (0 ,26 )
    w .string ('',27 )
    w .string ('',28 )
    w .string (ident ['tag29'],29 )

def _head (w ,cmd ,reqid ,id_obj :dict |None =None ):
    ident =id_obj or get_jce_identity ()
    w .int (reqid ,0 )
    w .int (cmd ,1 )
    w .struct (lambda ww :_qua (ww ,ident ),2 )
    w .string (APP_ID ,3 )
    w .string (ident ['guid'],4 )
    w .int (0 ,8 )
    w .int (0 ,9 )
    w .int (0 ,10 )
    w .struct (lambda ww :ww .int (1 ,0 ),12 )

def _wrap (cmd ,body ,reqid ,id_obj :dict |None =None ):
    ident =id_obj or get_jce_identity ()
    w =W ()
    w .struct (lambda ww :_head (ww ,cmd ,reqid ,ident ),0 )
    w .bytes (body ,1 )
    w .struct (lambda ww :ww .int (0 ,0 ),2 )
    reqcmd =w .out ()
    inner =bytearray ([38 ])+struct .pack ('<i',len (reqcmd )+17 )+bytes ([1 ])+b'\x00'*10 +reqcmd +bytes ([40 ])
    comp =gzip .compress (bytes (inner ))
    out =bytearray ([19 ])+struct .pack ('>i',0 )+struct .pack ('>H',2 )+struct .pack ('>H',65281 )
    out +=struct .pack ('>H',cmd )+struct .pack ('>H',0 )+struct .pack ('>q',reqid )
    out +=struct .pack ('>i',531 )+struct .pack ('>i',QMF_APP_ID )+struct .pack ('>q',BIZ_ID )
    g =ident ['guid'].encode ('ascii')[:32 ]
    out +=g +b'\x00'*(32 -len (g ))
    out +=struct .pack ('>b',QMF_PLATFORM )+struct .pack ('>i',QMF_CLIENT_VER )+b'\x00'*6 
    out +=bytes ([0 ])+struct .pack ('>H',0 )+struct .pack ('>H',0 )
    out +=struct .pack ('>i',len (inner ))+comp +bytes ([3 ])
    struct .pack_into ('>i',out ,1 ,len (out ))
    return bytes (out )

def _unwrap (data ):
    if data [:1 ]!=b'\x13'or data [-1 :]!=b'\x03'or len (data )<90 :
        return None 
    total_len =struct .unpack ('>i',data [1 :5 ])[0 ]
    if total_len !=len (data ):
        return None
    flags =struct .unpack ('>i',data [21 :25 ])[0 ]
    payload =data [89 :-1 ]
    if flags &2 :
        payload =gzip .decompress (payload )
    if payload [:1 ]!=b'&'or payload [-1 :]!=b'(':
        return None 
    rc =R (payload [16 :-1 ]).struct ()
    return rc .get (1 )or b''

def _jce_playback_candidates (url :str )->list [str ]:
    if not url :
        return []
    if not _JCE_PRIMARY_CDN_RE .match (url ):
        return [url ]
    bk =_JCE_PRIMARY_CDN_RE .sub (r'\1bktlivecloud-playback-cdn\2',url ,count =1 )
    return [url ,bk ]

def _jce_playlist_headers ()->dict :
    ident =get_jce_identity ()
    return {
        'User-Agent':'qqlive',
        'UID':ident ['guid'],
        'Accept':'application/vnd.apple.mpegurl,application/x-mpegURL,*/*',
    }

class DeadHostError (RuntimeError ):
    pass 

def _send_jce_timeshift_once (body :bytes ,ident :dict )->dict :
    CMD =25312 
    reqid =int (time .time ()*1000 )&2147483647 
    packet =_wrap (CMD ,body ,reqid ,ident )
    req =urllib .request .Request ('https://jacc.ysp.cctv.cn',data =packet ,method ='POST')
    req .add_header ('Content-Type','application/octet-stream')
    with urllib .request .urlopen (req ,timeout =12 )as resp :
        raw =resp .read ()
    resp_body =_unwrap (raw )
    if not resp_body :
        raise RuntimeError ('bad response')
    return R (resp_body ).struct ()

def jce_timeshift_url (pid ,sid ,start ,end ,stream ='fhd',*,is_foreground :bool =True ,cancel_check =None ):
    w =W ()
    w .string (pid ,0 )
    w .string (sid ,1 )
    w .long (int (start ),2 )
    w .long (int (end ),3 )
    w .string (stream or 'fhd',4 )
    body =w .out ()
    ident =get_jce_identity ()
    global_jce_gate .acquire (is_foreground =is_foreground ,cancel_check =cancel_check )
    succeeded =False
    rate_limited =False
    try :
        m =_send_jce_timeshift_once (body ,ident )
        err =m .get (0 ,0 )
        if err ==35005 :
            global_jce_gate .last_success_at =time .monotonic ()
            global_jce_gate .sleep_in_flight (JCE_COOLDOWN_SEC ,cancel_check =cancel_check )
            m =_send_jce_timeshift_once (body ,ident )
            err =m .get (0 ,0 )
            if err ==35005 :
                rate_limited =True
        if err !=0 :
            raise RuntimeError (m .get (1 ,'errCode=%s'%err ))
        url =m .get (2 ,'')
        if not url :
            raise RuntimeError ('empty m3u8')
        if 'liverecord.video.cloud.cctv.com'in url :
            succeeded =True
            raise DeadHostError ('dead cdn host')
        succeeded =True
        return url
    finally :
        global_jce_gate .release (succeeded =succeeded ,rate_limited =rate_limited )
_CK_PLATFORM =4330403 
_CK_APPVER ='V8.22.1035.3031'
_CK_TEA =bytes .fromhex ('59b2f7cf725ef43c34fdd7c123411ed3')
_CK_GTEA =bytes .fromhex ('110DBEC10C23E7D2E56A1CAD6914EF1B')
_CK_XOR =bytes ([132 ,46 ,237 ,8 ,240 ,102 ,230 ,234 ,72 ,180 ,202 ,169 ,145 ,237 ,111 ,243 ])
_CK_GXOR =bytes ([179 ,201 ,83 ,160 ,105 ,19 ,173 ,77 ])
def _u32 (v ):
    return v &4294967295 
def _tea_blk (blk ,key ):
    y ,z =struct .unpack ('>2I',blk )
    k =struct .unpack ('>4I',key )
    s =0 
    for _ in range (16 ):
        s =_u32 (s +2654435769 )
        y =_u32 (y +_u32 (_u32 (_u32 (z <<4 )+k [0 ])^_u32 (z +s )^_u32 ((z >>5 )+k [1 ])))
        z =_u32 (z +_u32 (_u32 (_u32 (y <<4 )+k [2 ])^_u32 (y +s )^_u32 ((y >>5 )+k [3 ])))
    return struct .pack ('>2I',y ,z )
def _cksum (buf ):
    v =0 
    for b in buf :
        v =131 *v +b &2147483647 
    return v 
def _tea_pkt (data ,key ):
    pad =(8 -(len (data )+10 )%8 )%8 
    plain =bytes ([os .urandom (1 )[0 ]&248 |pad ])+os .urandom (pad )+os .urandom (2 )+data +bytes (7 )
    out ,pp ,pc =(b'',bytes (8 ),bytes (8 ))
    for off in range (0 ,len (plain ),8 ):
        mixed =bytes ((a ^b for a ,b in zip (plain [off :off +8 ],pc )))
        enc =_tea_blk (mixed ,key )
        cipher =bytes ((a ^b for a ,b in zip (enc ,pp )))
        out +=cipher 
        pp ,pc =(mixed ,cipher )
    return out 
def _lp (s ):
    d =s .encode ()if isinstance (s ,str )else s 
    return struct .pack ('>H',len (d ))+d 
def _ck_guard (ts ,guid ):
    def tail (v ):
        t =str (v )
        return t [-5 :]if len (t )>=5 else ''
    body =struct .pack ('>I',ts )+_lp (tail (guid ))+_lp (tail ('null'))+_lp (tail ('null'))+_lp ('-1')
    plain =_lp (body )
    enc =_tea_pkt (plain ,_CK_GTEA )+struct .pack ('>I',_cksum (plain ))
    enc =bytes ((a ^_CK_GXOR [i &7 ]for i ,a in enumerate (enc )))
    return enc .hex ().upper ()
def _ckey (channel_id ):
    ts =int (time .time ())
    guid =os .urandom (16 ).hex ()
    guard =_ck_guard (ts ,guid )
    uid =os .urandom (4 ).hex ().upper ()
    body =bytes .fromhex ('0000004200000004000004d2')+struct .pack ('>I',_CK_PLATFORM )+struct .pack ('>I',0 )+struct .pack ('>I',ts )+_lp ('dcgh')+_lp ('_zj1A5Gh6QYcxWjIUGos2w==')+_lp (_CK_APPVER )+_lp (str (channel_id ))+_lp (guid )+struct .pack ('>I',1 )+struct .pack ('>I',1 )+_lp (uid )+_lp ('nil')+_lp ('57eab0c4-2c58-44c6-8ae9-dd2757525dc5')+_lp ('nil')+_lp ('v0.1.000')+_lp ('com.cctv.yangshipin.app.iphone')+_lp (str (_CK_PLATFORM ))+_lp ('ex_json_bus')+_lp ('ex_json_vs')+_lp (guard )
    pkt =bytearray (struct .pack ('>H',len (body ))+body )
    pkt [18 :22 ]=struct .pack ('>I',_cksum (bytes (pkt )))
    pkt =bytes (pkt )
    enc =_tea_pkt (pkt ,_CK_TEA )+struct .pack ('>I',_cksum (pkt ))
    enc =bytes ((a ^_CK_XOR [i &15 ]for i ,a in enumerate (enc )))
    b64 =base64 .b64encode (enc ).decode ().replace ('+','_').replace ('/','-').rstrip ('=')
    return {'cKey':'--01'+b64 ,'guid':guid ,'ts':ts ,'flowId':'%s_%d'%(uuid .uuid4 ().hex .upper (),_CK_PLATFORM )}
_BK_H264 =base64 .b64encode (b'H(30:1080,60:1080|30:1080,60:1080)').decode ()

# 取址全局限速：bkliveinfo/流媒体 CDN 对同一出口的高频请求会记失败，
# 连续打满就会进入「返回成功但地址不可用」的软限流状态（实测过）。
# 这里用全局最小间隔把并发取址摊平，宁可慢半秒也不要触发风控。
_BK_SIGN_LOCK =threading .Lock ()
_BK_SIGN_LAST =[0.0 ]
_BK_SIGN_MIN_GAP =0.45 
# 上游软限流状态：bkliveinfo 会「取址成功、但返回的地址一律 403」，连续出现说明
# 这个出口已经被记进风控。此时继续请求只会加深限制、延长恢复时间，所以进入静默期，
# 期间直接快速失败，不再向上游取址。
_BK_SOFT_LIMIT ={'fails':0 ,'until':0.0 ,'last':0.0 ,'level':0 }
# 静默期从 1 分钟起步，逐级加长：偶发问题 1 分钟就能自愈，
# 真的被上游限制时再逐步拉长（3 → 8 → 15 分钟上限），任何一次成功立即归零。
_BK_SOFT_WINDOWS =(60.0 ,180.0 ,480.0 ,900.0 )
# 只有「多个不同频道在短时间内都被上游拒绝」才说明是出口整体被限制。
# 单个频道被拒更可能是该频道的地址/节点问题，交给频道级冷却处理；
# 若拿单频道失败直接全局停摆，一次网络抖动就会让所有频道都看不了。
# 阈值取 3、窗口取 3 分钟：曾出现「两个频道被拒、其余频道仍可正常播放」的情况，
# 2 个会造成误判；而单个频道被拒要跑完多轮重试才判定（一次十几秒），
# 窗口太短会来不及攒到 3 个，所以放宽到 3 分钟。
_BK_FAIL_CHANNELS ={}
_BK_FAIL_CHANNEL_WINDOW =180.0 
_BK_FAIL_CHANNEL_MIN =3 
def _bk_soft_limited ():
    return time .time ()<_BK_SOFT_LIMIT ['until']
def _bk_soft_limit_left ():
    return max (0 ,int (_BK_SOFT_LIMIT ['until']-time .time ()))
def _bk_soft_limit_blocked ():
    # 供上层判断「当前是出口被限制」而不是频道本身不可用
    return _bk_soft_limited ()
def _bk_note_soft_limit (channel =''):
    now =time .time ()
    if now <_BK_SOFT_LIMIT ['until']:
        return 
    if channel :
        _BK_FAIL_CHANNELS [channel ]=now 
    # 只统计最近 3 分钟内的拒绝，过期的自动清掉，避免零散的偶发失败累积成误判
    for k ,ts in list (_BK_FAIL_CHANNELS .items ()):
        if now -ts >_BK_FAIL_CHANNEL_WINDOW :
            _BK_FAIL_CHANNELS .pop (k ,None )
    if len (_BK_FAIL_CHANNELS )<_BK_FAIL_CHANNEL_MIN :
        return 
    _BK_FAIL_CHANNELS .clear ()
    lvl =min (_BK_SOFT_LIMIT ['level'],len (_BK_SOFT_WINDOWS )-1 )
    wait =_BK_SOFT_WINDOWS [lvl ]
    _BK_SOFT_LIMIT ['level']=lvl +1 
    _BK_SOFT_LIMIT ['until']=now +wait 
    log ('[网络] 多个频道被上游拒绝，静默 %d 秒，暂停取址以免加深限制'%int (wait ),min_interval =30.0 )
def _bk_clear_soft_limit ():
    # 仅在真正取到可用播放列表时调用：已经恢复，退避层级与待确认的失败频道一并清零，
    # 下一次若再触发，仍从最短静默（1 分钟）重新开始。
    _BK_FAIL_CHANNELS .clear ()
    _BK_SOFT_LIMIT ['fails']=0 
    _BK_SOFT_LIMIT ['level']=0 
def _bk_sign_gate ():
    with _BK_SIGN_LOCK :
        gap =_BK_SIGN_MIN_GAP -(time .time ()-_BK_SIGN_LAST [0 ])
        if gap >0 :
            time .sleep (gap )
        _BK_SIGN_LAST [0 ]=time .time ()
def _bk_url_rank (u ):
    """bk 播放地址优先级：主址 → 免鉴权节点 → 字母序兜底。"""
    host =(url_host (u )or '').lower ()
    backup =1 if host .startswith ('bk')else 0
    signed =1 if live_playback_host_needs_signed_headers (host )else 0
    rejected =1 if _bk_host_rejected (u )else 0
    return (rejected ,backup ,signed ,u )

# CDN 节点级拒绝记忆：同一条 playurl 在 A 节点 403、换个节点即可 200。
# 「被拒」只说明这个节点对我们不放行，不代表频道不可用，
# 所以记录到 host 上并在排序里靠后，下一次取址若能拿到好节点就直接可用。
_BK_REJECTED_HOSTS ={}
_BK_REJECTED_TTL =90.0
def _bk_mark_host_rejected (u ):
    host =(url_host (u )or '').lower ()
    if host :
        _BK_REJECTED_HOSTS [host ]=time .time ()
def _bk_host_rejected (u ):
    host =(url_host (u )or '').lower ()
    ts =_BK_REJECTED_HOSTS .get (host )
    if not ts :
        return False
    if time .time ()-ts >_BK_REJECTED_TTL :
        _BK_REJECTED_HOSTS .pop (host ,None )
        return False
    return True

# 取址诊断信息用线程局部存：全局变量会被后台刷新线程覆盖，导致
# 「这条 URL 到底属于哪个频道」都判断不了。
_BK_TLS =threading .local ()
def _bk_diag_set (**kw ):
    for k ,v in kw .items ():
        setattr (_BK_TLS ,k ,v )
def _bk_diag_get (name ,default =None ):
    return getattr (_BK_TLS ,name ,default )
# 取址（bkliveinfo）走哪条 TLS 栈：'py' = Python OpenSSL，'java' = 系统 OkHttp。
# 两者 TLS 指纹不同，CDN 反爬可能对脚本指纹「不报错、只发无效地址」，需要实测定案。
BK_SIGN_VIA ='py'
# 取址实际使用的地址族（'4'/'6'/''=自动）。拉取必须与取址同族，
# 上游会把播放签权绑定到取址源地址族，错配必 403。默认 IPv4，兼容性最好。
_BK_SIGN_FAMILY =['4']
def bk_playurls (channel_id ,live_pid ,defn ='fhd',via =None ,family ='' ,playbacktime =0 ):
    if _bk_soft_limited ():
        raise YsptpError (f'上游暂不可用，{_bk_soft_limit_left ()} 秒后自动重试')
    _bk_sign_gate ()
    t =_ckey (channel_id )
    q =urllib .parse .urlencode ({'atime':'120','livepid':live_pid ,'cnlid':channel_id ,'appVer':_CK_APPVER ,'app_version':'300090','caplv':'1','cmd':'2','defn':defn ,'device':'iPhone','encryptVer':'4.2','getpreviewinfo':'0','hevclv':'0','lang':'zh-Hans_CN','livequeue':'0','logintype':'1','nettype':'1','newnettype':'1','newplatform':str (_CK_PLATFORM ),'platform':str (_CK_PLATFORM ),'sdtfrom':'v3021','spacode':'23','spaudio':'1','spdemuxer':'6','spdrm':'2','spdynamicrange':'1','spflv':'1','spflvaudio':'1','sphdrfps':'60','sphttps':'1','spvcode':_BK_H264 ,'spvideo':'4','stream':'1','system':'1','sysver':'ios18.2.1','uhd_flag':'0','cKey':t ['cKey'],'guid':t ['guid'],'fntick':str (t ['ts']),'flowid':t ['flowId'],'playbacktime':str (int (playbacktime ))})
    url ='https://bkliveinfo.ysp.cctv.cn/?'+q 
    _bk_diag_set (url =url )
    hdrs ={'User-Agent':'qqlive','Accept':'application/json'}
    t0 =time .time ()
    body =None 
    final_url =None 
    mode =(via or '').lower ()
    # 地址族一致性：【关键】上游会把播放签权（vkey）绑定到取址请求的源地址族，
    # 拉取时必须用同一族的源地址，否则一律 403。此前取址走 Python（IPv6 出口）、
    # 拉取走系统栈（IPv4 出口），两族错配，表现为"取址成功、列表/分片全 403"。
    # 现在取址优先走系统栈并显式指定族（默认 IPv4），让整条链路同族。
    fam =family or _BK_SIGN_FAMILY [0 ]
    if mode =='py':
        order =['py']
    elif mode =='java':
        order =['java']
    else :
        order =['java','py']
    # IPv6 在「有地址但无实际出口」的盒子上每次都要干等到超时才回 IPv4，
    # 给 IPv6 更短超时快速失败；IPv4 是可靠出口，给足时间避免偶发慢连误判。
    _sign_timeout =1.5 if fam =='6'else 4.0 
    _fam_t0 =time .time ()
    for m in order :
        if m =='java':
            if _java_http ()is None :
                continue 
            try :
                body ,final_url =_java_fetch_text (url ,hdrs ,_sign_timeout ,fam )
            except Exception :
                body =None 
            if body :
                _BK_SIGN_FAMILY [0 ]=fam 
                break 
        else :
            try :
                req =urllib .request .Request (url ,headers =hdrs )
                with urllib .request .urlopen (req ,timeout =_sign_timeout )as r :
                    body =r .read ().decode ()
                    final_url =r .geturl ()
                # urllib 不暴露实际选用的族，拉取端交回自动选择以免错配
                _BK_SIGN_FAMILY [0 ]=''
                break 
            except Exception :
                body =None 
    _fam_elapsed =time .time ()-_fam_t0 
    # 有些盒子有全局 IPv6 地址、内核也选得出默认路由，但运营商侧 IPv6 实际
    # 不通：IPv6 取址要么两栈都失败，要么先干等一次连接超时（实测 4s）才由
    # IPv4 兜底成功。两种情况 IPv6 都是「又慢又白等」，按实测失败/超时临时
    # 拉黑 IPv6 5 分钟，期间 _bk_family_order 直接只走 IPv4，省掉这段白等。
    # 只拉黑 IPv6：IPv4 是唯一可靠出口，绝不能被拉黑；阈值 2.5s 只识别慢
    # 的 IPv6，IPv4 正常取址 <1s 不会误伤。
    if fam =='6'and (body is None or _fam_elapsed >2.5 ):
        _BK_FAMILY_DOWN ['6']=time .time ()+_BK_FAMILY_DOWN_TTL 
    if body is None :
        raise YsptpError ('取址失败：两条栈均未返回内容')
    if final_url and final_url !=url :
        # 参数被改写会导致服务端签出的地址不可用，必须记录
        try :
            _a =urllib .parse .parse_qs (urllib .parse .urlsplit (url ).query )
            _b =urllib .parse .parse_qs (urllib .parse .urlsplit (final_url ).query )
            _diff =[k for k in set (_a )|set (_b )if _a .get (k )!=_b .get (k )]
            log (f'[网络] 取址 URL 被改写，差异参数: {_diff [:6 ]}',min_interval =5.0 )
        except Exception :
            pass 
    elapsed =time .time ()-t0 
    if elapsed >3.0 :
        log (f'[网络] bkliveinfo 取址耗时 {elapsed :.1f}s（地址仅约 10s 有效，过慢会拿到过期地址）',min_interval =15.0 )
    p =json .loads (body )
    try :
        _bk_diag_set (info ={k :p .get (k )for k in ('iretcode','livepid','cnlid','cdn_name','previewcnt','restpreviewcnt','playback','errinfo','extraInfo','vcode','vkey_renew_interval')},
                      keys =sorted (p .keys ()),
                      small ={k :v for k ,v in p .items ()if len (str (v ))<160 })
    except Exception :
        _bk_diag_set (info ={})
    if int (p .get ('iretcode',-1 ))!=0 :
        raise RuntimeError ('iretcode=%s %s'%(p .get ('iretcode'),p .get ('errinfo','')))
    urls =[]
    if p .get ('playurl'):
        urls .append (p ['playurl'])
    bu =p .get ('backurl_list')or p .get ('backurlList')or p .get ('backurl')
    if isinstance (bu ,list ):
        for it in bu :
            urls .append (it if isinstance (it ,str )else it .get ('url')or it .get ('playurl')or '')
    elif isinstance (bu ,str ):
        urls +=[x for x in re .split ('[;,]',bu )if x .strip ()]
    urls =[u for u in dict .fromkeys (urls )if u and '.cctv.'in u ]
    if not urls :
        raise RuntimeError ('no playurl')
    # 排序规则来自实测（同一时刻、同一个可用 token）：
    #   playurl = live-dtocnc-cdn      -> 200
    #   backurl = bklive-dtocnc-cdn    -> 403
    # 也就是说带 `bk` 前缀的是「备用」地址，对播放器是死的。原实现把 bklive-
    # 排在最前面，等于每次刷新都先撞一遍死地址，白耗一轮还可能被风控记一次失败。
    urls .sort (key =_bk_url_rank )
    # 取址响应里的 http_header 携带本次播放的鉴权 UID。上游会把它与签发的
    # 播放地址绑定，拉取 m3u8 时必须原样带上，否则「取址成功、列表 403」。
    # 旧实现直接丢弃这个字段，只用固定 UA/Referer，卫视因此在两族上都被拒。
    rh ={}
    supplied =p .get ('http_header')
    if isinstance (supplied ,dict ):
        for k ,v in supplied .items ():
            if k .lower ()not in ('user-agent',)and isinstance (v ,str )and v and v .isascii ()and v .isprintable ():
                rh [k ]=header_value_clean (v )
    return urls ,rh 
def bk_urls_direct_safe (channel_id ,live_pid ,defn ='fhd',max_try =2 ,family ='' ,playbacktime =0 ):
    """移动端：bkliveinfo 约 1/3 概率只返回 hlsliveali/liveten 节点，
    这类节点要求 APPID/APPSIGN/APPRANDOMSTR 鉴权头；移动端没有对应的设备签名头缓存，
    /proxy.ts 转发会报 missing cached signed playback headers -> 500，
    播放器裸连这类节点又必 403 -> 频道彻底播不了。
    dtocnc 节点可裸连（实测 206），故反复换取直到拿到可裸连节点组。
    带上限避免上游持续只给鉴权节点时死循环；实在拿不到就原样返回。"""
    urls ,hdrs =bk_playurls (channel_id ,live_pid ,defn ,family =family ,playbacktime =playbacktime )
    for _ in range (max_try ):
        hosts =[urllib .parse .urlsplit (u ).hostname or '' for u in urls ]
        if hosts and not all (live_playback_host_needs_signed_headers (h )for h in hosts ):
            return urls ,hdrs 
        urls ,hdrs =bk_playurls (channel_id ,live_pid ,defn ,family =family ,playbacktime =playbacktime )
    return urls ,hdrs 
def _probe_fetch (url ,via ,timeout =6.0 ,family ='' ,headers =None ):
    """按指定 TLS 栈拉一次，返回 {status,elapsed_ms,body_head}。"""
    hdrs =dict (headers )if headers else {'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'}
    t0 =time .time ()
    out ={'via':via ,'host':url_host (url )}
    if via =='java':
        try :
            st ,_ct ,txt ,_fu =_java_fetch_raw (url ,hdrs ,timeout ,family )
            out ['status']=st 
            out ['body']=(txt or '')[:80 ]
        except Exception as e :
            out ['status']=-1 
            out ['body']=str (e )[:80 ]
    else :
        try :
            req =urllib .request .Request (url ,headers =hdrs )
            with urllib .request .urlopen (req ,timeout =timeout )as r :
                out ['status']=r .status 
                out ['body']=r .read ()[:80 ].decode ('utf-8','replace')
        except urllib .error .HTTPError as he :
            out ['status']=he .code 
            try :
                out ['body']=he .read ()[:80 ].decode ('utf-8','replace')
            except Exception :
                pass 
        except Exception as e :
            out ['status']=-1 
            out ['body']=str (e )[:80 ]
    out ['elapsed_ms']=int ((time .time ()-t0 )*1000 )
    return out 
def _probe_round (sid ,pid ,defn ,sign_via ,family =''):
    """取址一次 → 立即用两条栈各拉一次，返回整轮记录。"""
    rep ={'sign':sign_via ,'family':family }
    try :
        urls ,hdrs =bk_playurls (sid ,pid ,defn ,via =sign_via ,family =family )
    except Exception as e :
        rep ['error']=str (e )[:100 ]
        return rep 
    rep ['urls']=[url_host (u )for u in urls ]
    rep ['info']=_bk_diag_get ('info',{})
    fetch_hdrs =dict (hdrs )
    fetch_hdrs .setdefault ('User-Agent','qqlive')
    fetch_hdrs .setdefault ('Referer','https://live.cctv.cn/')
    fetch_hdrs .setdefault ('Accept','*/*')
    res =[]
    for u in urls [:4 ]:
        res .append ({'host':url_host (u ),'java':_probe_fetch (u ,'java' ,headers =fetch_hdrs )['status']})
    rep ['fetch']=res 
    return rep 
def fetch_abs_playlist (url ,depth =0 ,headers :dict |None =None ,timeout :float =8.0 ,family =''):
    # 用 http.client 而非 urllib：bk CDN 的 nginx 会拦截 urllib 请求指纹返回 403，
    # 而 http.client 手动构造的请求头（Host/UA/Accept/Referer）实测可正常 200。
    # 与 /proxy.ts 的转发实现保持一致，手机端无需额外二进制。
    req_headers =dict (headers )if headers else {'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'}
    text ,final =_http_fetch_text (url ,req_headers ,timeout ,family =family )
    if depth <2 :
        lines =text .splitlines ()
        for i ,ln in enumerate (lines ):
            if ln .strip ().startswith ('#EXT-X-STREAM-INF'):
                for j in range (i +1 ,len (lines )):
                    s =lines [j ].strip ()
                    if s and (not s .startswith ('#')):
                        return fetch_abs_playlist (urllib .parse .urljoin (final ,s ),depth +1 ,headers =req_headers ,timeout =timeout ,family =family )
                break 
    out =[]
    for ln in text .splitlines ():
        s =ln .strip ()
        if s and (not s .startswith ('#')):
            out .append (urllib .parse .urljoin (final ,s ))
        else :
            out .append (ln )
    return '\n'.join (out )
# ============================================================
# 系统 HTTP 栈（OkHttp）桥
# ------------------------------------------------------------
# 电视盒子实测：Python 标准库（OpenSSL TLS 指纹）请求央视/卫视 CDN 的 m3u8
# 会被 nginx 反爬稳定判为脚本客户端并返回 403（每 5~10 秒刷新一次全部 403），
# 播放列表因此拿不到，只能反复播陈旧缓存。
# 桌面便携版能播是因为 Windows 自带 curl.exe（Schannel 指纹），Android 没有 curl。
# 这里改由 Kotlin 侧 OkHttp（系统 Conscrypt 栈，与真实 App 指纹一致）代发请求。
# ============================================================
_JAVA_HTTP_BRIDGE =None 
_JAVA_HTTP_INITED =False 

def _java_http ():
    """返回 Kotlin 侧 YspHttpBridge；桌面/无桥环境返回 None。"""
    global _JAVA_HTTP_BRIDGE ,_JAVA_HTTP_INITED 
    if _JAVA_HTTP_INITED :
        return _JAVA_HTTP_BRIDGE 
    _JAVA_HTTP_INITED =True 
    try :
        from java import jclass 
        _JAVA_HTTP_BRIDGE =jclass ('top.yogiczy.mytv.net.YspHttpBridge')
        log ('[网络] 已接入系统 HTTP 栈 (OkHttp)，播放列表改由系统 TLS 抓取')
    except Exception as e :
        _JAVA_HTTP_BRIDGE =None 
        log (f'[网络] 系统 HTTP 栈不可用，回落 Python 直连: {str (e )[:60]}')
    return _JAVA_HTTP_BRIDGE 

def _java_fetch_raw (url ,headers ,timeout =8.0 ,family =''):
    """系统 HTTP 栈请求，返回 (status, content_type, text, final_url)。
    桥不可用返回 None；连不上返回 status=0。"""
    bridge =_java_http ()
    if bridge is None :
        return None 
    clean ={k :v for k ,v in (headers or {}).items ()if k .lower ()!='host'}
    try :
        payload =json .dumps (clean ,ensure_ascii =False )
        res =bridge .fetch (url ,payload ,int (max (3.0 ,float (timeout ))*1000 ),'GET',family )
    except Exception as e :
        log (f'[网络] 系统 HTTP 栈调用异常: {str (e )[:80]}',min_interval =20.0 )
        return None 
    if res is None :
        return None 
    try :
        status =int (res .status or 0 )
        raw_body =res .body 
        raw_body =bytes (raw_body )if raw_body is not None else b''
        try :
            text =raw_body .decode ('utf-8')
        except UnicodeDecodeError :
            # 上游的错误页多为 GBK（如"请求被拒绝"类中文页），用 gbk 再解一次
            text =raw_body .decode ('gbk','replace')
        final_url =res .finalUrl or url 
        content_type =res .contentType or ''
        err =res .error or ''
        remote_ip =res .remoteIp or ''
        jheaders =res .headers or ''
        jelapsed =int (res .elapsedMs or 0 )
        jattempts =int (res .attempts or 0 )
        jsent_url =res .sentUrl or ''
        jsent_hdrs =res .sentHeaders or ''
    except Exception as e :
        log (f'[网络] 系统 HTTP 栈结果解析失败: {str (e )[:60]}',min_interval =20.0 )
        return None 
    if status ==0 :
        log (f'[网络] 系统 HTTP 栈请求失败: {str (err )[:80]}',min_interval =20.0 )
    elif status not in (200 ,206 ):
        # 把上游拒绝的具体地址与错误页标题打出来，便于定位：签名过期 / 节点风控 / DNS 选点
        snip =text or ''
        mt =re .search (r'<title[^>]*>(.*?)</title>',snip ,re .S |re .I )
        if mt :
            snip =re .sub (r'\s+',' ',mt .group (1 )).strip ()
        else :
            snip =re .sub (r'<[^>]+>',' ',snip )
            snip =re .sub (r'\s+',' ',snip ).strip ()
        _diff =''
        if jsent_url and jsent_url !=url :
            _diff =f' || 实发URL {jsent_url [-70 :]}'
        log (f'[网络] 上游 {status } ({remote_ip }/{jattempts }节点) {url [-40 :]} | {jelapsed }ms | {jsent_hdrs [:150 ]}{_diff }',min_interval =4.0 )
    return status ,content_type ,text ,final_url 

def _java_fetch_text (url ,headers ,timeout =8.0 ,family =''):
    """返回 (text, final_url)；桥不可用时返回 (None, None)。
    上游明确返回非 2xx 时抛 HTTPError，避免调用方换别的方式重复请求、加重风控。"""
    raw =_java_fetch_raw (url ,headers ,timeout ,family )
    if raw is None :
        return None ,None 
    status ,_ct ,text ,final_url =raw 
    if 200 <=status <300 :
        return text ,final_url 
    if status ==0 :
        return None ,None 
    raise urllib .error .HTTPError (url ,status ,http .client .responses .get (status ,'error'),None ,None )

def _java_fetch_bytes (url ,headers ,timeout =20.0 ,range_header =None ,method ='GET'):
    """系统 HTTP 栈取二进制（TS 分片），返回 (status, headers_dict, bytes)；
    桥不可用返回 None。支持 Range 透传与 HEAD。"""
    bridge =_java_http ()
    if bridge is None :
        return None 
    clean ={k :v for k ,v in (headers or {}).items ()if k .lower ()not in ('host','range','content-length')}
    if range_header :
        clean ['Range']=range_header 
    try :
        payload =json .dumps (clean ,ensure_ascii =False )
        res =bridge .fetch (url ,payload ,int (max (3.0 ,float (timeout ))*1000 ),method )
    except Exception as e :
        log (f'[网络] 分片请求异常: {str (e )[:80]}',min_interval =20.0 )
        return None 
    if res is None :
        return None 
    try :
        status =int (res .status or 0 )
        data =res .body 
        data =bytes (data )if data is not None else b''
        hdrs ={}
        if res .contentType :
            hdrs ['Content-Type']=str (res .contentType )
        if res .contentRange :
            hdrs ['Content-Range']=str (res .contentRange )
        if res .acceptRanges :
            hdrs ['Accept-Ranges']=str (res .acceptRanges )
        if data :
            hdrs ['Content-Length']=str (len (data ))
    except Exception as e :
        log (f'[网络] 分片结果解析失败: {str (e )[:60]}',min_interval =20.0 )
        return None 
    return status ,hdrs ,data 

def _http_fetch_text (url ,headers :dict ,timeout :float =8.0 ,max_redirects =3 ,family =''):
    """抓文本（m3u8），返回 (text, final_url)。
    Android 上优先系统 HTTP 栈（OkHttp，电视端唯一稳定路径）；桌面/无桥环境用
    http.client，curl 仅作最后兜底。跟随重定向。
    family 用于锁定地址族：上游会把播放签权绑定到取址时的源地址族，
    取址与拉取必须同族，否则必 403。"""
    if _java_http() is not None:
        # 系统栈可用时优先走它：Python OpenSSL 在盒子上必被 CDN 判脚本 403。
        # 上游明确返回错误码时直接上抛（换栈重试只会加重风控）；
        # 仅当系统栈在网络层就失败（DNS/连接）时，才回落下面的原生实现。
        try:
            text, final_url = _java_fetch_text(url, dict(headers) if headers else {}, timeout, family)
        except urllib.error.HTTPError:
            raise
        if text is not None:
            return text, (final_url or url)
    last_err =None
    cur =url 
    for _ in range (max_redirects ):
        parts =urllib .parse .urlsplit (cur )
        scheme =(parts .scheme or 'https').lower ()
        host =parts .hostname 
        if not host :
            raise ValueError (f'no host in url: {cur }')
        port =parts .port or (443 if scheme =='https' else 80 )
        target =parts .path or '/'
        if parts .query :
            target +='?'+parts .query 
        h =dict (headers )
        h .setdefault ('Host',host )
        if scheme =='https' :
            ctx =ssl .create_default_context ()
            conn =http .client .HTTPSConnection (host ,port ,timeout =timeout ,context =ctx )
        else :
            conn =http .client .HTTPConnection (host ,port ,timeout =timeout )
        try :
            conn .request ('GET',target ,headers =h )
            resp =conn .getresponse ()
            if resp .status in (301 ,302 ,303 ,307 ,308 ):
                loc =resp .getheader ('Location')
                resp .read ()
                if not loc :
                    raise RuntimeError ('redirect without Location')
                cur =urllib .parse .urljoin (cur ,loc )
                continue 
            if resp .status !=200 :
                body =resp .read ()
                last_err =urllib .error .HTTPError (cur ,resp .status ,resp .reason ,resp .getheaders (),body )
                break 
            data =resp .read ()
            return data .decode ('utf-8','replace'),cur 
        except (OSError ,ssl .SSLError ,http .client .HTTPException )as e :
            last_err =e 
            break 
        finally :
            try :
                conn .close ()
            except Exception :
                pass 
    # 兜底：部分 Android/Chaquopy 环境的 TLS 指纹被 CDN nginx 拒（403），
    # 系统 curl 可正常请求。用 curl 重试，避免频道整体打不开。
    try :
        text =_curl_fetch_text (url ,headers ,timeout )
        if text is not None :
            return text ,url
    except Exception :
        pass 
    if last_err :
        raise last_err 
    raise RuntimeError ('fetch failed')

def _curl_fetch_text (url ,headers :dict ,timeout :float ):
    """用系统 curl 抓文本；无 curl 返回 None。仅作 http.client 被拒时的兜底。"""
    exe =shutil .which ('curl')
    if not exe :
        for p in ('/system/bin/curl','/usr/bin/curl','/bin/curl'):
            if os .path .exists (p ):
                exe =p 
                break 
    if not exe :
        log ('[网络] curl 兜底: 系统无 curl 可用',min_interval =30.0 )
        return None
    cmd =[exe ,'-sSL','--fail','--max-time',str (max (3 ,int (timeout )))]
    for k ,v in headers .items ():
        if k .lower ()=='host':
            continue
        cmd +=['-H',f'{k }: {v }']
    cmd .append (url )
    try :
        # 不用 capture_output=True：Chaquopy 的 tempfile.TemporaryFile 在 __del__ 有 bug
        # （'bytes' object has no attribute 'close'），显式 PIPE + DEVNULL 规避。
        p =subprocess .Popen (cmd ,stdout =subprocess .PIPE ,stderr =subprocess .PIPE )
        out ,err =p .communicate (timeout =timeout +6 )
    except Exception as e :
        log (f'[网络] curl 兜底调用失败: {str (e )[:60]}',min_interval =30.0 )
        return None
    if p .returncode !=0 :
        log (f'[网络] curl 兜底返回 {p .returncode}: {err .decode ("utf-8","replace")[:50]}',min_interval =30.0 )
        return None
    text =out .decode ('utf-8','replace')
    log (f'[网络] curl 兜底成功 ({len (text) } 字节)',min_interval =30.0 )
    return text

_catchup_url_cache :collections .OrderedDict [tuple [str ,int ,int ],tuple [str ,float ]] =collections .OrderedDict ()
_catchup_cache_lock =threading .Lock ()

def _get_cached_catchup_url (key :tuple [str ,int ,int ])->str |None :
    now =time .time ()
    with _catchup_cache_lock :
        item =_catchup_url_cache .get (key )
        if not item :
            return None
        url ,exp =item
        if now >=exp :
            _catchup_url_cache .pop (key ,None )
            return None
        _catchup_url_cache .move_to_end (key )
        return url

def _set_cached_catchup_url (key :tuple [str ,int ,int ],url :str )->None :
    now =time .time ()
    with _catchup_cache_lock :
        _catchup_url_cache [key ]=(url ,now +JCE_CATCHUP_CACHE_TTL )
        _catchup_url_cache .move_to_end (key )
        while len (_catchup_url_cache )>JCE_CATCHUP_CACHE_MAX :
            _catchup_url_cache .popitem (last =False )

def _evict_cached_catchup_url (key :tuple [str ,int ,int ])->None :
    with _catchup_cache_lock :
        _catchup_url_cache .pop (key ,None )

def fetch_jce_catchup_playlist (ch ,start_ts :int ,end_ts :int ,cancel_check =None )->str :
    cache_key =(ch .slug ,int (start_ts ),int (end_ts ))
    headers =_jce_playlist_headers ()
    for attempt in range (2 ):
        cached_url =_get_cached_catchup_url (cache_key )if attempt ==0 else None
        if cached_url :
            m3u8_url =cached_url
        else :
            m3u8_url =jce_timeshift_url (ch .pid ,ch .sid ,start_ts ,end_ts ,ch .defn ,is_foreground =True ,cancel_check =cancel_check )
            _set_cached_catchup_url (cache_key ,m3u8_url )
        last_err =None
        for cand in _jce_playback_candidates (m3u8_url ):
            try :
                pl =fetch_abs_playlist (cand ,headers =headers ,timeout =8.0 )
                if '#EXTM3U'in pl :
                    if cand !=m3u8_url :
                        _set_cached_catchup_url (cache_key ,cand )
                    return pl
                last_err =RuntimeError ('invalid catchup playlist')
            except Exception as e :
                last_err =e
        if cached_url :
            _evict_cached_catchup_url (cache_key )
            continue
        if last_err :
            raise last_err
    raise RuntimeError ('catchup playlist unavailable')
DEFAULT_CHANNELS =[
('cctv1','CCTV-1 综合','2024078201','600001859','fhd'),
('cctv2','CCTV-2 财经','2024075401','600001800','fhd'),
('cctv3','CCTV-3 综艺','2024068501','600001801','fhd'),
('cctv4','CCTV-4 中文国际','2029797101','600001814','fhd'),
('cctv5','CCTV-5 体育','2024078401','600001818','fhd'),
('cctv5p','CCTV-5+ 体育赛事','2024078001','600001817','fhd'),
('cctv6','CCTV-6 电影','2013693901','600108442','fhd'),
('cctv7','CCTV-7 国防军事','2024072001','600004092','fhd'),
('cctv8','CCTV-8 电视剧','2029793001','600001803','fhd'),
('cctv9','CCTV-9 纪录','2024078601','600004078','fhd'),
('cctv10','CCTV-10 科教','2024078701','600001805','fhd'),
('cctv11','CCTV-11 戏曲','2027248701','600001806','fhd'),
('cctv12','CCTV-12 社会与法','2027248801','600001807','fhd'),
('cctv13','CCTV-13 新闻','2029797201','600001811','fhd'),
('cctv14','CCTV-14 少儿','2027248901','600001809','fhd'),
('cctv15','CCTV-15 音乐','2027249001','600001815','fhd'),
('cctv16','CCTV-16 奥林匹克','2027249101','600098637','fhd'),
('cctv164k','CCTV-16 4K','2027249301','600099502','fhd'),
('cctv17','CCTV-17 农业农村','2027249401','600001810','fhd'),
('cctv4k','CCTV-4K 超高清','2029810301','600002264','fhd'),
('cctv8k','CCTV-8K 超高清','2026774101','600156816','fhd'),
('cgtn','CGTN','2024181701','600014550','fhd'),
('cgtnfr','CGTN 法语','2024181801','600084704','fhd'),
('cgtnru','CGTN 俄语','2024181901','600084758','fhd'),
('cgtnar','CGTN 阿拉伯语','2024182001','600084782','fhd'),
('cgtnes','CGTN 西班牙语','2024182101','600084744','fhd'),
('cgtndoc','CGTN 纪录','2024182301','600084781','fhd'),
('cctvfyjc','CCTV 风云剧场','2025637102','600099658','shd'),
('cctvdyjc','CCTV 第一剧场','2026874202','600099655','shd'),
('cctvhjjc','CCTV 怀旧剧场','2026874302','600099620','shd'),
('bjws','北京卫视','2024052703','600002309','fhd'),
('jsws','江苏卫视','2024171103','600002521','fhd'),
('dfws','东方卫视','2024054503','600002483','fhd'),
('zjws','浙江卫视','2024054703','600002520','fhd'),
('hnws','湖南卫视','2024054803','600002475','fhd'),
('hbws','湖北卫视','2024171203','600002508','fhd'),
('gdws','广东卫视','2024060903','600002485','fhd'),
('gxws','广西卫视','2024060703','600002509','fhd'),
('hljws','黑龙江卫视','2029797003','600002498','fhd'),
('hainanws','海南卫视','2024055603','600002506','fhd'),
('cqws','重庆卫视','2024061103','600002531','fhd'),
('szws','深圳卫视','2024061303','600002481','fhd'),
('scws','四川卫视','2024061403','600002516','fhd'),
('henanws','河南卫视','2029797303','600002525','fhd'),
('dnws','东南卫视','2024061503','600002484','fhd'),
('gzws','贵州卫视','2024061603','600002490','fhd'),
('jxws','江西卫视','2024061703','600002503','fhd'),
('lnws','辽宁卫视','2024171303','600002505','fhd'),
('ahws','安徽卫视','2024171403','600002532','fhd'),
('hebws','河北卫视','2024171503','600002493','fhd'),
('sdws','山东卫视','2029787903','600002513','fhd'),
('tjws','天津卫视','2019927003','600152137','fhd'),
('jlws','吉林卫视','2025561503','600190405','fhd'),
('saxws','陕西卫视','2029795103','600190400','fhd'),
('nxws','宁夏卫视','2025608503','600190737','fhd'),
('nmgws','内蒙古卫视','2025561203','600190401','fhd'),
('ynws','云南卫视','2025561303','600190402','fhd'),
('shanxiws','山西卫视','2025560803','600190407','fhd'),
('gsws','甘肃卫视','2025561703','600190408','fhd'),
('qhws','青海卫视','2025559103','600190406','fhd'),
('xizangws','西藏卫视','2025558003','600190403','fhd'),
('xjws','新疆卫视','2050898603','600152138','fhd'),
('cetv1','CETV-1','2022823801','600171827','fhd'),
('guoxue','国学频道','2029360403','600213139','fhd')
]
ALIAS_MAP ={
'anhuiws':'ahws','beijingws':'bjws','cctv16hd':'cctv16','cctv5plus':'cctv5p',
'cctvdiyijuchang':'cctvdyjc','cctvfengyunjuchang':'cctvfyjc','cctvhuaijiujuchang':'cctvhjjc',
'cgtnalaboyu':'cgtnar','cgtneyu':'cgtnru','cgtnfayu':'cgtnfr','cgtnwaiyujilu':'cgtndoc',
'cgtnxibanyayu':'cgtnes','chongqingws':'cqws','dongfangws':'dfws','fujiandongnanws':'dnws',
'guangdongws':'gdws','guangxiws':'gxws','guizhouws':'gzws','hebeiws':'hebws',
'heilongjiangws':'hljws','hubeiws':'hbws','hunanws':'hnws','jiangsuws':'jsws',
'jiangxiws':'jxws','jilinws':'jlws','liaoningws':'lnws','neimengguws':'nmgws',
'ningxiaws':'nxws','qinghaiws':'qhws','shandongws':'sdws','shannxiws':'saxws',
'shenzhenws':'szws','sichuanws':'scws','tianjinws':'tjws','xinjiangws':'xjws',
'yunnanws':'ynws','zhejiangws':'zjws'
}
TVG_IDS ={
'cctv1':'CCTV1','cctv2':'CCTV2','cctv3':'CCTV3','cctv4':'CCTV4',
'cctv5':'CCTV5','cctv5p':'CCTV5+','cctv6':'CCTV6','cctv7':'CCTV7',
'cctv8':'CCTV8','cctv9':'CCTV9','cctv10':'CCTV10','cctv11':'CCTV11',
'cctv12':'CCTV12','cctv13':'CCTV13','cctv14':'CCTV14','cctv15':'CCTV15',
'cctv16':'CCTV16','cctv164k':'CCTV16','cctv17':'CCTV17','cctv4k':'CCTV4K',
'cctv8k':'CCTV-8K','cgtn':'CGTN英语','cgtnfr':'CGTN法语','cgtnru':'CGTN俄语',
'cgtnar':'CGTN阿语','cgtnes':'CGTN西语','cgtndoc':'CGTN纪录',
'cctvdyjc':'CCTV第一剧场','cctvfyjc':'CCTV风云剧场','cctvhjjc':'CCTV怀旧剧场',
'cetv1':'CETV1','bjws':'北京卫视','jsws':'江苏卫视','dfws':'东方卫视',
'zjws':'浙江卫视','hnws':'湖南卫视','hbws':'湖北卫视','gdws':'广东卫视',
'gxws':'广西卫视','hljws':'黑龙江卫视','hainanws':'海南卫视','cqws':'重庆卫视',
'szws':'深圳卫视','scws':'四川卫视','henanws':'河南卫视','dnws':'东南卫视',
'gzws':'贵州卫视','jxws':'江西卫视','lnws':'辽宁卫视','ahws':'安徽卫视',
'hebws':'河北卫视','sdws':'山东卫视','tjws':'天津卫视','jlws':'吉林卫视',
'saxws':'陕西卫视','nxws':'宁夏卫视','nmgws':'内蒙古卫视','ynws':'云南卫视',
'shanxiws':'山西卫视','qhws':'青海卫视','xizangws':'西藏卫视','xjws':'新疆卫视',
'gsws':'甘肃卫视','guoxue':'国学'
}
LOGO_BASE ='https://garysclub.sharewithyou.dpdns.org/logos/ysp-live-logos'
UA ='Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36'
REFRESH_INTERVAL =10 
IDLE_TIMEOUT =120 
LINK_IDLE_TIMEOUT =15.0 
WINDOW =300 
MAX_SEGS =120 
BK_URL_TTL =300 
BACKEND_CHANNELS ={
'cctv1','cctv2','cctv3','cctv4','cctv5','cctv5p','cctv7','cctv8',
'cctv9','cctv10','cctv11','cctv12','cctv13','cctv14','cctv15',
'cctv16','cctv17','cctv4k','cctv8k','cctv164k','cgtn','cgtnfr',
'cgtnru','cgtnar','cgtnes','cgtndoc'
}
TRUE_4K_CHANNELS ={'cctv4k','cctv8k','cctv164k'}
active_backend_channels =set (BACKEND_CHANNELS )
TIMESHIFT_SUPPORTED ={
"cctv1","cctv2","cctv3","cctv4","cctv5","cctv5p","cctv6","cctv7","cctv8","cctv9","cctv10",
"cctv11","cctv12","cctv13","cctv14","cctv15","cctv16","cctv164k","cctv17","cctv4k","cctv8k",
"cctvfyjc","cctvdyjc","cctvhjjc",
"cgtn","cgtnfr","cgtnru","cgtnar","cgtnes","cgtndoc","cetv1","guoxue",
"bjws","jsws","dfws","zjws","hnws","hbws","gdws","gxws",
"hljws","hainanws","cqws","szws","scws","henanws","dnws",
"gzws","jxws","lnws","ahws","hebws","sdws","tjws","jlws",
"saxws","nxws","nmgws","ynws","shanxiws","qhws","xizangws","xjws","gsws"
}
def get_channel_group (slug :str )->str :
    s =ALIAS_MAP .get (slug .lower (),slug .lower ())
    if s .startswith ("cctv")or s .startswith ("cgtn"):
        return "央视"
    return "卫视"
def parse_catchup_time_val (val_str :str |None )->int |None :
    if not val_str :
        return None 
    val =val_str .strip ()
    if not val :
        return None 
    cst =datetime .timezone (datetime .timedelta (hours =8 ))
    if 'T'in val or ('-'in val and ':'in val ):
        try :
            iso_val =val [:-1 ]+'+00:00'if val .upper ().endswith ('Z')else val 
            dt =datetime .datetime .fromisoformat (iso_val )
            if dt .tzinfo is None :
                dt =dt .replace (tzinfo =cst )
            return int (dt .timestamp ())
        except Exception :
            pass 
    is_utc =val .upper ().endswith ('Z')
    clean_val =re .sub (r'\.\d+','',val )
    digits ="".join (c for c in clean_val if c .isdigit ())
    if not digits :
        return None 
    if len (digits )==10 :
        return int (digits )
    if len (digits )==13 :
        return int (int (digits )/1000 )
    tz =datetime .timezone .utc if is_utc else cst 
    if len (digits )>=14 :
        try :
            dt =datetime .datetime .strptime (digits [:14 ],"%Y%m%d%H%M%S").replace (tzinfo =tz )
            return int (dt .timestamp ())
        except Exception :
            pass 
    if len (digits )==12 :
        try :
            dt =datetime .datetime .strptime (digits ,"%Y%m%d%H%M").replace (tzinfo =tz )
            return int (dt .timestamp ())
        except Exception :
            pass 
    return None 
def parse_catchup_query (query_str :str )->tuple [int ,int ]|None :
    if not query_str :
        return None 
    qs =urllib .parse .parse_qs (query_str )
    now =int (time .time ())
    start_ts =None 
    end_ts =None 
    if "playseek"in qs :
        ps =qs ["playseek"][0 ]
        if "-"in ps :
            parts =ps .split ("-",1 )
            start_ts =parse_catchup_time_val (parts [0 ])
            end_ts =parse_catchup_time_val (parts [1 ])
        else :
            start_ts =parse_catchup_time_val (ps )
    if not start_ts and "start"in qs :
        start_ts =parse_catchup_time_val (qs ["start"][0 ])
    if not end_ts and "end"in qs :
        end_ts =parse_catchup_time_val (qs ["end"][0 ])
    if not start_ts and "utc"in qs :
        start_ts =parse_catchup_time_val (qs ["utc"][0 ])
    if not end_ts and "lutc"in qs :
        end_ts =parse_catchup_time_val (qs ["lutc"][0 ])
    if not start_ts and "starttime"in qs :
        start_ts =parse_catchup_time_val (qs ["starttime"][0 ])
    if not end_ts and "endtime"in qs :
        end_ts =parse_catchup_time_val (qs ["endtime"][0 ])
    if start_ts is not None :
        if end_ts is None or end_ts <=start_ts :
            end_ts =max (start_ts +60 ,min (start_ts +7200 ,now ))
        return start_ts ,end_ts 
    return None 

# ============================================================
# BK 时移回看（精简移植自 v20261203）
# ------------------------------------------------------------
# 旧实现的回看走 JCE 设备协议时移，上游常返回空 m3u8（empty m3u8），
# 表现为「列表里显示支持回看，一点就播不出来」。新版改用 bkliveinfo 的
# playbacktime 参数直接取回看时段的 BK 线路，链路与直播同源，可用性高得多。
# 这里只移植回看所需的最小集合：独立取址 -> 拉 m3u8 -> 裁到结束时间 ->
# 分片改写为本机 /proxy.ts。分片代理沿用直播已验证的转发逻辑，不动直播链路。
# 取址仍沿用项目的 _ckey 签名（与新版常量一致），保证真机环境可用。
# ============================================================
_BK_CU_LOCK =threading .Lock ()
_BK_CU_CACHE =collections .OrderedDict ()  # (slug,start,end) -> {'url','headers','ts'}
_BK_CU_CACHE_MAX =48 
_BK_CU_CACHE_TTL =240.0 

def _cu_pdt_ts (val :str )->float |None :
    s =str (val or '').strip ()
    if s .upper ().endswith ('Z'):
        s =s [:-1 ]+'+00:00'
    try :
        dt =datetime .datetime .fromisoformat (s )
        if dt .tzinfo is None :
            dt =dt .replace (tzinfo =datetime .timezone (datetime .timedelta (hours =8 )))
        return dt .timestamp ()
    except Exception :
        return None 

def _cu_is_copyright_error (msg :str )->bool :
    text =str (msg or '')
    low =text .lower ()
    return (('iretcode=12'in text )or ('iretcode=55'in text )or ('iretcode=57'in text )
            or ('版权'in text )or ('chinadrm'in low )or ('sm4-cbc'in low ))

def _cu_is_drm (playlist :str )->bool :
    for line in str (playlist or '').splitlines ():
        s =line .strip ()
        if not s .startswith (('#EXT-X-KEY:','#EXT-X-SESSION-KEY:')):
            continue 
        up =s .upper ()
        if ('METHOD=SM4-CBC'in up )or ('METHOD=SAMPLE-AES'in up )or ('URN:UUID:3D5E6D35-9B9A-41E8-B843-DD3C6E72C42C'in up ):
            return True 
    return False 

def _cu_apply_endlist (playlist :str ,end_ts :int ,now :float )->str :
    """已播完的时段：按 PDT 裁掉结束时间之后的分片并补 ENDLIST，
    让播放器把它当成 VOD 播放而不是继续等直播窗口。"""
    if end_ts >=now -60 :
        return playlist 
    header ,segments ,cur_tags ,cur_pdt ,in_segs =[] ,[] ,[] ,None ,False 
    has_end =False 
    for line in playlist .splitlines ():
        s =line .strip ()
        if s =='#EXT-X-ENDLIST':
            has_end =True 
            continue 
        if s .startswith ('#EXT-X-PROGRAM-DATE-TIME:'):
            in_segs =True 
            cur_pdt =_cu_pdt_ts (s .split (':',1 )[1 ])
            cur_tags .append (line )
            continue 
        if s .startswith (('#EXTINF:','#EXT-X-DISCONTINUITY','#EXT-X-KEY:','#EXT-X-MAP:','#EXT-X-BYTERANGE:')):
            in_segs =True 
            cur_tags .append (line )
            continue 
        if s and not s .startswith ('#'):
            in_segs =True 
            cur_tags .append (line )
            segments .append ((cur_pdt ,cur_tags ))
            cur_tags ,cur_pdt =[] ,None 
            continue 
        (header if not in_segs else cur_tags ).append (line )
    if not segments or not any (p is not None for p ,_ in segments ):
        return playlist 
    kept ,max_pdt ,reached ,kept_n =[] ,None ,False ,0 
    for pdt ,seg_lines in segments :
        if pdt is not None and pdt >end_ts :
            reached =True 
            break 
        kept .extend (seg_lines )
        kept_n +=1 
        if pdt is not None :
            max_pdt =pdt 
    if kept_n ==0 :
        return playlist 
    if max_pdt is not None and max_pdt >=end_ts -10 :
        reached =True 
    if not reached and not has_end :
        return playlist 
    out =header +kept 
    if reached or has_end :
        out .append ('#EXT-X-ENDLIST')
    return '\n'.join (out )+('\n'if playlist .endswith ('\n')else '')

def _cu_take_urls (channel_id ,live_pid ,defn ,playbacktime ,family ):
    """带 playbacktime 取 bkliveinfo 地址。返回 (urls, headers)。
    只取网络与解析，不触碰直播用的 _BK_SIGN_FAMILY / 限流状态。"""
    _bk_sign_gate ()
    t =_ckey (channel_id )
    q =urllib .parse .urlencode ({'atime':'120','livepid':live_pid ,'cnlid':channel_id ,'appVer':_CK_APPVER ,'app_version':'300090','caplv':'1','cmd':'2','defn':defn ,'device':'iPhone','encryptVer':'4.2','getpreviewinfo':'0','hevclv':'0','lang':'zh-Hans_CN','livequeue':'0','logintype':'1','nettype':'1','newnettype':'1','newplatform':str (_CK_PLATFORM ),'platform':str (_CK_PLATFORM ),'sdtfrom':'v3021','spacode':'23','spaudio':'1','spdemuxer':'6','spdrm':'2','spdynamicrange':'1','spflv':'1','spflvaudio':'1','sphdrfps':'60','sphttps':'1','spvcode':_BK_H264 ,'spvideo':'4','stream':'1','system':'1','sysver':'ios18.2.1','uhd_flag':'0','cKey':t ['cKey'],'guid':t ['guid'],'fntick':str (t ['ts']),'flowid':t ['flowId'],'playbacktime':str (int (playbacktime ))})
    url ='https://bkliveinfo.ysp.cctv.cn/?'+q 
    hdrs ={'User-Agent':'qqlive','Accept':'application/json'}
    body =None 
    use_fam =family or ''
    if _java_http ()is not None :
        try :
            body ,_ =_java_fetch_text (url ,hdrs ,7.0 ,use_fam )
            if body :
                _BK_SIGN_FAMILY [0 ]=use_fam or '4' 
        except Exception :
            body =None 
    if not body :
        try :
            req =urllib .request .Request (url ,headers =hdrs )
            with urllib .request .urlopen (req ,timeout =7 )as r :
                body =r .read ().decode ('utf-8','replace')
            # urllib 不暴露实际族，拉取端回到自动选择以免签权族错配
            _BK_SIGN_FAMILY [0 ]=''
        except Exception :
            body =None 
    if not body :
        raise RuntimeError ('回看取址失败：两条栈均未返回内容')
    p =json .loads (body )
    code =int (p .get ('iretcode',-1 ))
    if code !=0 :
        log (f'[{channel_id}] 回看取址 iretcode={code} {p.get("errinfo","")}',min_interval =5.0 )
        raise RuntimeError ('iretcode=%s %s'%(code ,p .get ('errinfo','')))
    urls =[]
    if p .get ('playurl'):
        urls .append (p ['playurl'])
    bu =p .get ('backurl_list')or p .get ('backurlList')or p .get ('backurl')
    if isinstance (bu ,list ):
        for it in bu :
            urls .append (it if isinstance (it ,str )else (it .get ('url')or it .get ('playurl')or ''))
    elif isinstance (bu ,str ):
        urls +=[x for x in re .split ('[;,]',bu )if x .strip ()]
    urls =[u for u in dict .fromkeys (urls )if u and '.cctv.'in u ]
    if not urls :
        raise RuntimeError ('回看取址无可用 playurl')
    urls .sort (key =_bk_url_rank )
    rh ={}
    supplied =p .get ('http_header')
    if isinstance (supplied ,dict ):
        for k ,v in supplied .items ():
            if k .lower ()not in ('uid','user-agent')and isinstance (v ,str )and v and v .isascii ()and v .isprintable ():
                rh [k ]=header_value_clean (v )
    return urls ,rh 

def _cu_resolve (ch ,playback_ts ,family ):
    """取址 -> 拉列表，返回可代理的 {url, headers, playlist}。"""
    deadline =time .monotonic ()+12.0 
    last_err ='bk catchup unavailable'
    for _round in range (4 ):
        if _round >0 and time .monotonic ()>=deadline :
            break 
        try :
            urls ,hdrs =_cu_take_urls (ch .sid ,ch .pid ,ch .defn ,playback_ts ,family )
        except Exception as e :
            if _cu_is_copyright_error (str (e )):
                raise 
            last_err =f'{type (e ).__name__ }: {e }'
            time .sleep (0.3 *(_round +1 ))
            continue 
        for cand in urls [:4 ]:
            if time .monotonic ()>=deadline :
                break 
            try :
                pl =fetch_abs_playlist (cand ,headers =hdrs ,timeout =4.0 )
                if not pl .lstrip ().startswith ('#EXTM3U')or '#EXTINF:'not in pl :
                    last_err ='invalid bk catchup playlist'
                    continue 
                if _cu_is_drm (pl ):
                    raise RuntimeError ('ChinaDRM (SM4-CBC) 加密流暂不支持第三方解密')
                return {'url':cand ,'headers':dict (hdrs ),'playlist':pl ,'ts':time .monotonic ()}
            except urllib .error .HTTPError as e :
                last_err =f'HTTPError: HTTP {e .code }'
                if e .code in (403 ,404 ,451 )and _round <2 :
                    break 
            except Exception as e :
                if _cu_is_copyright_error (str (e )):
                    raise 
                last_err =f'{type (e ).__name__ }: {e }'
    log (f'[{ch.slug}] BK 回看取址/拉取失败: {last_err }',min_interval =5.0 )
    raise RuntimeError (last_err )

def _cu_first_seq_pdt (playlist ):
    """从列表里取首个序号型分片的 (seq, pdt)，用于双点校准。"""
    try :
        pending_pdt =None 
        for line in _rs_lines (playlist ):
            s =line .strip ()
            if s .startswith ('#EXT-X-PROGRAM-DATE-TIME:'):
                pending_pdt =_cu_pdt_ts (s .split (':',1 )[1 ])
                continue 
            if s and not s .startswith ('#')and (s .startswith ('http://')or s .startswith ('https://')):
                m =_CU_SEQ_SEG_RE .match (s )
                if m and pending_pdt is not None :
                    return (int (m .group (2 )),float (pending_pdt ))
                pending_pdt =None 
    except Exception :
        pass 
    return None 

def fetch_bk_catchup_playlist (ch ,start_ts :int ,end_ts :int ):
    """回看播放列表：取时段起点 -> 拉 BK 列表 -> 裁到结束时间 -> 分片走本机代理。"""
    key =(ch .slug ,int (start_ts ),int (end_ts ))
    now_mono =time .monotonic ()
    with _BK_CU_LOCK :
        item =_BK_CU_CACHE .get (key )
        if item and now_mono -item ['ts']<_BK_CU_CACHE_TTL :
            cached =dict (item )
        else :
            cached =None 
            _BK_CU_CACHE .pop (key ,None )
    if cached is not None :
        try :
            pl =fetch_abs_playlist (cached ['url'],headers =cached ['headers'],timeout =3.0 )
            if pl .lstrip ().startswith ('#EXTM3U')and '#EXTINF:'in pl :
                return _cu_render (ch ,pl ,end_ts ,start_ts ,cached .get ('calib'))
        except Exception :
            with _BK_CU_LOCK :
                _BK_CU_CACHE .pop (key ,None )
    res =_cu_resolve (ch ,start_ts ,_BK_SIGN_FAMILY [0 ])
    # 双点校准：序号与时间的真实比例（约 5.2s/序号）和 5 片窗口的 EXTINF
    # 中位数（5~9s）经常差 30% 以上，只按中位数推演会把 30 分钟节目少推
    # 三分之一的分片，播放器放完列表就停在半路（表现为"放一会完全卡住"）。
    # 官方新版同样做法：再取时段末尾一个点，用两点 seq/PDT 差分求真实比例。
    calib =None 
    try :
        now_wall =int (time .time ())
        end_probe =min (int (end_ts )-15 ,now_wall -15 )
        if end_probe >=int (start_ts )+60 :
            res_b =_cu_resolve (ch ,end_probe ,_BK_SIGN_FAMILY [0 ])
            pa =_cu_first_seq_pdt (res ['playlist'])
            pb =_cu_first_seq_pdt (res_b ['playlist'])
            if pa and pb and pb [0 ]>pa [0 ]and (pb [1 ]-pa [1 ])>60 :
                calib =(pb [1 ]-pa [1 ])/(pb [0 ]-pa [0 ])
                if not (1.5 <=calib <=10.0 ):
                    calib =None 
    except Exception :
        calib =None 
    with _BK_CU_LOCK :
        _BK_CU_CACHE [key ]={'url':res ['url'],'headers':res ['headers'],'ts':res ['ts'],'calib':calib }
        _BK_CU_CACHE .move_to_end (key )
        while len (_BK_CU_CACHE )>_BK_CU_CACHE_MAX :
            _BK_CU_CACHE .popitem (last =False )
    return _cu_render (ch ,res ['playlist'],end_ts ,start_ts ,calib )

_CU_SEQ_SEG_RE =re .compile (r'^(.*?\d+-\d+-)(\d+)(\.ts(?:\?.*)?)$')
# 回看前瞻预取：时移 CDN 单片常被随机截断，现拉+Range 续传补全要 3~8s，
# 而回看片长仅约 5.5s，播放器边播边拉必然追不上 -> 周期性卡顿（取片速度 <
# 播放速度，缓冲区被吃空）。播放器请求第 N 片时，后台提前把后续 4 片拉进
# RAM 缓存，播放器再取时直接 HIT-RAM 秒出。2 路并发 + 全局去重 + 标记防递归。
_CU_PREFETCH_MARK ='X-Cu-Prefetch'
_CU_PF_LOCK =threading .Lock ()
_CU_PF_INFLIGHT :set [str ]=set ()
def _cu_spawn_prefetch (real_url :str ,port :int )->None :
    try :
        m =_CU_SEQ_SEG_RE .match (real_url )
        if not m :
            return 
        seq =int (m .group (2 ))
        prefix ,suffix =m .group (1 ),m .group (3 )
        plan =[]
        for d in (1 ,2 ,3 ,4 ):
            nxt =f'{prefix }{seq +d }{suffix }'
            tok =base64 .urlsafe_b64encode (nxt .encode ('utf-8')).rstrip (b'=').decode ('ascii')
            plan .append ((nxt ,tok ))
    except Exception :
        return 
    tasks =[]
    with _CU_PF_LOCK :
        for nxt ,tok in plan :
            if tok in _CU_PF_INFLIGHT :
                continue 
            if global_ts_cache .get (_seg_stable_key (nxt ))is not None :
                continue 
            _CU_PF_INFLIGHT .add (tok )
            tasks .append ((nxt ,tok ))
    if not tasks :
        return 
    def _one (nxt ,tok ):
        try :
            _opener =urllib .request .build_opener (urllib .request .ProxyHandler ({}))
            _req =urllib .request .Request (
                f'http://127.0.0.1:{port }/proxy.ts?={tok }',
                headers ={_CU_PREFETCH_MARK :'1'},
            )
            with _opener .open (_req ,timeout =25 )as _r :
                _r .read ()
        except Exception :
            pass 
        finally :
            with _CU_PF_LOCK :
                _CU_PF_INFLIGHT .discard (tok )
    queue =list (tasks )
    def _worker ():
        while True :
            with _CU_PF_LOCK :
                if not queue :
                    return 
                _n ,_t =queue .pop (0 )
            _one (_n ,_t )
            time .sleep (0.15 )
    for _ in range (2 ):
        threading .Thread (target =_worker ,daemon =True ).start ()
def _cu_expand_seq (playlist ,end_ts ,start_ts =None ,calib =None ):
    """时移接口每次只回一个约 5 片的滑动窗口，不足以覆盖一个节目。
    若分片 URL 是「...-<seq>.ts」序号型且带 PDT，则按序号推演出覆盖到
    end_ts 的完整分片列表；每片 URL 只替换序号、沿用同一套签名参数
    （实测时移签名对后续序号同样有效），返回完整列表文本；不满足条件返回 None。
    calib 为双点校准出的「每序号对应秒数」，比窗口内 EXTINF 中位数更接近真实。"""
    try :
        lines =_rs_lines (playlist )
    except Exception :
        return None 
    # 解析出 (序号, 前缀, 后缀, 时长, pdt)，只保留序号型分片
    entries =[]
    prefix =suffix =None 
    pending_dur ,pending_pdt =None ,None 
    for line in lines :
        s =line .strip ()
        if s .startswith ('#EXTINF:'):
            try :
                pending_dur =float (s .split (':',1 )[1 ].split (',')[0 ])
            except Exception :
                pending_dur =None 
            continue 
        if s .startswith ('#EXT-X-PROGRAM-DATE-TIME:'):
            pending_pdt =_cu_pdt_ts (s .split (':',1 )[1 ])
            continue 
        if s and not s .startswith ('#')and (s .startswith ('http://')or s .startswith ('https://')):
            m =_CU_SEQ_SEG_RE .match (s )
            if m :
                entries .append ((int (m .group (2 )),m .group (1 ),m .group (3 ),pending_dur ,pending_pdt ))
                if prefix is None :
                    prefix ,suffix =m .group (1 ),m .group (3 )
            pending_dur =pending_pdt =None 
            continue 
    if len (entries )<2 or prefix is None :
        return None 
    entries .sort (key =lambda e :e [0 ])
    start_seq =entries [0 ][0 ]
    # 每序号秒数：双点校准优先；无校准时退回 EXTINF 中位数。
    # 注意序号步长恒为 1，但每片时长 5~9s 不等，中位数与真实的
    # 「时间/序号」比例可差 30%+，会导致推演列表偏短（提前放完卡住）。
    durs =sorted (e [3 ]for e in entries if e [3 ]and e [3 ]>0 )
    avg_dur =durs [len (durs )//2 ]if durs else 5.0 
    if calib :
        avg_dur =float (calib )
    start_pdt =next ((e [4 ]for e in entries if e [4 ]is not None ),None )
    if not calib and not durs and start_pdt is not None :
        pdt_durs =[e [4 ]for e in entries if e [4 ]is not None ]
        if len (pdt_durs )>=2 :
            span =pdt_durs [-1 ]-pdt_durs [0 ]
            if span >0 :
                avg_dur =max (1.5 ,min (10.0 ,span /(len (pdt_durs )-1 )))
    # 推演到 end_ts。已播完时段 end_ts 固定；进行中时段以当前时刻为界。
    target =float (end_ts )
    if start_pdt is None :
        return None 
    span_sec =target -start_pdt 
    if span_sec <=0 or span_sec >6 *3600 :
        return None 
    end_seq =start_seq +int (span_sec /avg_dur )
    end_seq =min (start_seq +3600 ,max (entries [-1 ][0 ],end_seq ))
    if end_seq <=entries [-1 ][0 ]:
        return None 
    # 上游回看窗口的首片常早于用户选择的节目起点（例如节目开始前几十秒的
    # 广告）。若照单全收，播放器会从列表第一片播起，看起来像"回看没跳到节目"。
    first_seq ,first_pdt =start_seq ,start_pdt 
    if start_ts is not None :
        try :
            skip =int ((float (start_ts )-start_pdt )/avg_dur )
            if 0 <skip <=30 :
                first_seq =start_seq +skip 
                first_pdt =start_pdt +skip *avg_dur 
        except (TypeError ,ValueError ):
            pass 
    if first_seq >end_seq :
        first_seq ,first_pdt =start_seq ,start_pdt 
    origin =f'http://127.0.0.1:{server_port }'
    known ={e [0 ]:e [3 ]for e in entries if e [3 ]and e [3 ]>0 }
    out =[
    '#EXTM3U',
    '#EXT-X-VERSION:3',
    '#EXT-X-PLAYLIST-TYPE:VOD',
    '#EXT-X-TARGETDURATION:12',
    f'#EXT-X-MEDIA-SEQUENCE:{first_seq }',
    f'#EXT-X-PROGRAM-DATE-TIME:{datetime .datetime .fromtimestamp (first_pdt ).astimezone ().isoformat ()}',
    ]
    for seq in range (first_seq ,end_seq +1 ):
        dur =known .get (seq ,avg_dur )
        raw =f'{prefix }{seq }{suffix }'
        tok =base64 .urlsafe_b64encode (raw .encode ('utf-8')).rstrip (b'=').decode ('ascii')
        out .append (f'#EXTINF:{dur :.3f},')
        out .append (f'{origin }/proxy.ts?={tok }')
    out .append ('#EXT-X-ENDLIST')
    log (f'[回看] 序号推演 {start_seq }->{end_seq } ({end_seq-start_seq+1 }片, 均长{avg_dur :.1f}s)',min_interval =20.0 )
    return '\n'.join (out )+'\n'

def _cu_render (ch ,playlist ,end_ts ,start_ts =None ,calib =None ):
    origin =f'http://127.0.0.1:{server_port }'
    # 先按原样代理一遍，拿到改写后的基础列表用于序号推演判定
    out :list [str ]=[]
    raw_segments :list [str ]=[]
    for line in _rs_lines (playlist ):
        s =line .strip ()
        if s .startswith (('#EXT-X-KEY:','#EXT-X-MAP:'))and 'URI="'in line :
            def _key_uri (m ):
                u =m .group (2 )
                au =urllib .parse .urljoin (origin ,u )
                tok =base64 .urlsafe_b64encode (au .encode ('utf-8')).rstrip (b'=').decode ('ascii')
                return m .group (1 )+f'{origin }/proxy.ts?={tok }'+m .group (3 )
            out .append (re .sub (r'([:,]URI=")([^"]+)(")',_key_uri ,line ))
            continue 
        if s .startswith (('http://','https://'))and is_ts_url (s ):
            tok =base64 .urlsafe_b64encode (s .encode ('utf-8')).rstrip (b'=').decode ('ascii')
            origin_line =f'{origin }/proxy.ts?={tok }'
            raw_segments .append (s )
            out .append (origin_line if line ==s else line .replace (s ,origin_line ))
            continue 
        out .append (line )
    base_text ='\n'.join (out )+'\n'
    # 序号型时移流：上游只给 5 片滑动窗口，推演补齐到整个时段，避免播几秒就循环/2004
    expanded =_cu_expand_seq (playlist ,end_ts ,start_ts ,calib )
    if expanded is not None :
        return expanded 
    text =_cu_apply_endlist (base_text ,end_ts ,time .time ())
    if '#EXT-X-PLAYLIST-TYPE:'not in text :
        text =text .replace ('#EXTM3U','#EXTM3U\n#EXT-X-PLAYLIST-TYPE:VOD',1 )
    return text 

_inflight_refresh :dict [str ,threading .Event ]={}
_inflight_lock =threading .Lock ()
def coalesce_refresh (slug :str ,refresh_fn ,timeout =None ):
    with _inflight_lock :
        if slug in _inflight_refresh :
            ev =_inflight_refresh [slug ]
            wait =True 
        else :
            ev =threading .Event ()
            _inflight_refresh [slug ]=ev 
            wait =False 
    if wait :
        ev .wait (timeout =6.0 if timeout is None else timeout )
        return 
    def _run ():
        try :
            refresh_fn ()
        finally :
            with _inflight_lock :
                _inflight_refresh .pop (slug ,None )
            ev .set ()
    t =threading .Thread (target =_run ,daemon =True )
    t .start ()
    if timeout is not None :
        ev .wait (timeout =timeout )
    else :
        t .join ()
class ApiFlowLimiter :
    def __init__ (self ,min_interval_ms :int =700 ,jitter_ms :int =250 ):
        self .min_interval =min_interval_ms /1000.0 
        self .jitter =jitter_ms /1000.0 
        self .lock =threading .Lock ()
        self .last_call =0.0 
    def wait_slot (self ):
        with self .lock :
            now =time .time ()
            target_delay =self .min_interval +random .uniform (0.0 ,self .jitter )
            diff =now -self .last_call 
            if diff <target_delay :
                time .sleep (target_delay -diff )
            self .last_call =time .time ()
global_flow_limiter =ApiFlowLimiter ()
class TsSegmentCache :
    def __init__ (self ,max_mb :int =100 ,max_age_sec :int =180 ):
        self .max_bytes =max_mb *1024 *1024 
        self .max_age =max_age_sec 
        self .lock =threading .Lock ()
        self .cache :dict [str ,tuple [bytes ,dict ,float ]]={}
        self .order =collections .deque ()
        self .curr_bytes =0 
        self .hits =0 
        self .misses =0 
    def get (self ,key :str )->tuple [bytes ,dict ]|None :
        with self .lock :
            item =self .cache .get (key )
            if not item :
                self .misses +=1 
                return None 
            data ,headers ,expire_at =item 
            if time .time ()>expire_at :
                self .cache .pop (key ,None )
                try :
                    self .order .remove (key )
                except ValueError :
                    pass 
                self .curr_bytes -=len (data )
                self .misses +=1 
                return None 
            self .hits +=1 
            return data ,headers 
    def set (self ,key :str ,data :bytes ,headers :dict ):
        with self .lock :
            if len (data )>self .max_bytes :
                return 
            if key in self .cache :
                old =self .cache .pop (key )
                self .curr_bytes -=len (old [0 ])
                try :
                    self .order .remove (key )
                except ValueError :
                    pass 
            now =time .time ()
            while (self .curr_bytes +len (data )>self .max_bytes )and self .order :
                old_key =self .order .popleft ()
                old_val =self .cache .pop (old_key ,None )
                if old_val :
                    self .curr_bytes -=len (old_val [0 ])
            self .cache [key ]=(data ,headers ,now +self .max_age )
            self .order .append (key )
            self .curr_bytes +=len (data )
    def stats (self )->dict :
        with self .lock :
            total =max (1 ,self .hits +self .misses )
            return {
            'count':len (self .cache ),
            'size_mb':round (self .curr_bytes /(1024 *1024 ),2 ),
            'hits':self .hits ,
            'misses':self .misses ,
            'hit_rate':f"{round (self .hits /total *100 ,1 )}%"
            }
global_ts_cache =TsSegmentCache (max_mb =200 )
# 同 URL 分片的在途拉取登记（singleflight）：上游 CDN 不允许对同一分片
# URL 并发请求，第二路会整体 403。预取线程与播放器并发拉同一片时必须合并。
_TS_INFLIGHT :dict ={}
_TS_INFLIGHT_LOCK =threading .Lock ()
class ChannelDirectory :
    def __init__ (self ):
        self .lock =threading .Lock ()
        self .channels_meta :dict [str ,dict ]={}
        self .canonical_slugs :list [str ]=[]
        self .load_defaults ()
    def load_defaults (self ):
        self .canonical_slugs .clear ()
        for slug ,name ,sid ,pid ,defn in DEFAULT_CHANNELS :
            grp =get_channel_group (slug )
            tid =TVG_IDS .get (slug ,slug .upper ())
            logo =f"{LOGO_BASE }/{slug }.png"
            self .channels_meta [slug ]={
            'slug':slug ,'name':name ,'sid':sid ,'pid':pid ,'defn':defn ,
            'logo':logo ,'group':grp ,'tvg_id':tid 
            }
            self .canonical_slugs .append (slug )
    def get_meta (self ,slug :str )->dict |None :
        slug =ALIAS_MAP .get (slug .lower (),slug .lower ())
        with self .lock :
            return self .channels_meta .get (slug )
    def all_channels (self )->list [dict ]:
        return self .unique_channels ()
    def unique_channels (self )->list [dict ]:
        with self .lock :
            return [self .channels_meta [s ]for s in self .canonical_slugs if s in self .channels_meta ]
global_channel_dir =ChannelDirectory ()
class LiveTimeline:
    def __init__(self):
        self.source = None
        self.offset = 0
        self.next_sequence = 0
        self.last_first = 0
        self.discontinuity_offset = 0
        self.last_discontinuity = 0
        self.boundary = None
        self.published_request = 0
        self.playlist = ''
        self.origin = ''

    @staticmethod
    def preserve_key_ivs(lines, first):
        implicit_key = None
        added_iv = False
        result = []
        for line in lines:
            if line.startswith('#EXT-X-KEY:'):
                attrs = dict(re.findall(r'(?:^|,)([A-Z0-9-]+)=("[^"]*"|[^,]*)', line.partition(':')[2]))
                if attrs.get('KEYFORMAT', '"identity"') == '"identity"':
                    implicit_key = None
                    if attrs.get('METHOD') != 'NONE' and 'IV' not in attrs:
                        implicit_key = line
                        continue
            if line.startswith('#EXTINF:'):
                if implicit_key:
                    result.append(f'{implicit_key},IV=0x{first:032x}')
                    added_iv = True
                first += 1
            result.append(line)
        if added_iv:
            version = next((i for i, s in enumerate(result) if s.startswith('#EXT-X-VERSION:')), None)
            if version is None:
                result.insert(1, '#EXT-X-VERSION:2')
            elif result[version] == '#EXT-X-VERSION:1':
                result[version] = '#EXT-X-VERSION:2'
        return result

    def publish(self, source, playlist, started, origin):
        if started < self.published_request:
            latest = self.playlist
            if origin != self.origin:
                for path in ('/proxy.ts?=', '/engine_proxy?url='):
                    latest = latest.replace('\n' + self.origin + path, '\n' + origin + path)
            return self.source, latest

        lines = [line.strip() for line in playlist.splitlines()]
        count = sum(line.startswith('#EXTINF:') for line in lines)
        if not count:
            return source, playlist
        sequence_tag = '#EXT-X-MEDIA-SEQUENCE:'
        disc_tag = '#EXT-X-DISCONTINUITY-SEQUENCE:'
        marker = '#EXT-X-DISCONTINUITY'
        first = next((int(s[len(sequence_tag):]) for s in lines
                      if s.startswith(sequence_tag) and s[len(sequence_tag):].isdigit()), 0)
        disc_first = next((int(s[len(disc_tag):]) for s in lines
                           if s.startswith(disc_tag) and s[len(disc_tag):].isdigit()), 0)
        switched = self.source is not None and (source != self.source or first < self.last_first)
        if switched:
            self.offset = self.next_sequence - first
            self.discontinuity_offset = self.last_discontinuity - disc_first
            first_uri = next((i for i, s in enumerate(lines) if s and not s.startswith('#')), len(lines))
            self.boundary = None if marker in lines[:first_uri] else first
        local_first = first + self.offset
        disc = disc_first + self.discontinuity_offset
        if self.boundary is not None and first > self.boundary:
            disc += 1
        insert_marker = self.boundary == first
        self.next_sequence = max(self.next_sequence, local_first + count)
        self.last_first = first
        self.last_discontinuity = max(self.last_discontinuity, disc + lines.count(marker) + int(insert_marker))
        lines = [s for s in lines if not s.startswith((sequence_tag, disc_tag, '#EXT-X-PLAYLIST-TYPE:'))
                 and s != '#EXT-X-ENDLIST']
        if self.offset and '#EXT-X-KEY:' in playlist:
            lines = self.preserve_key_ivs(lines, first)
        header = [f'{sequence_tag}{local_first}']
        if disc or disc_tag in playlist:
            header.append(f'{disc_tag}{disc}')
        if insert_marker:
            header.append(marker)
        lines[1:1] = header
        self.source = source
        self.published_request = started
        self.origin = origin
        self.playlist = '\n'.join(lines) + '\n'
        return source, self.playlist


class Channel :
    def __init__ (self ,slug ,name ,sid ,pid ,defn ):
        self .slug ,self .name ,self .sid ,self .pid ,self .defn =(slug ,name ,sid ,pid ,defn )
        self .lock =threading .Lock ()
        self .segments ={}
        self .order =deque ()
        self .seen_keys =deque (maxlen =2000 )
        self .seq =0 
        self .last_access =0.0 
        self .thread =None 
        self .last_error =''
        self .last_ok =0.0 
        self .mode ='jce'
        self .last_pdt =''
        self .jce_m3u8_url =''
        self .jce_url_soft_expire =0.0 
        self .jce_url_hard_expire =0.0 
        self .active_sockets :set =set ()
        self .had_client =False 
        self .last_client_left_at =0.0 
        self .bk_urls =[]
        self .bk_urls_time =0.0 
        self .bk_playlist =''
        self ._starting =False 
        self .last_built_playlist =''
        self .last_built_time =0.0 
        self.last_built_source = self.mode
        self.timeline = LiveTimeline()

    def register_client (self ,sock )->None :
        if sock is None :
            return
        with self .lock :
            self .active_sockets .add (sock )
            self .had_client =True

    def unregister_client (self ,sock )->None :
        if sock is None :
            return
        with self .lock :
            self .active_sockets .discard (sock )
            if not self .active_sockets :
                self .last_client_left_at =time .monotonic ()

    def has_live_client (self ,grace_sec :float =0.35 )->bool :
        with self .lock :
            if not self .had_client :
                return True
            dead =[s for s in self .active_sockets if _is_socket_closed (s )]
            for s in dead :
                self .active_sockets .discard (s )
            if self .active_sockets :
                return True
            if self .last_client_left_at <=0.0 :
                self .last_client_left_at =time .monotonic ()
            return (time .monotonic ()-self .last_client_left_at )<grace_sec

def seg_key (url ,pdt ):
    if pdt :
        return 'pdt:'+pdt 
    p =urllib .parse .urlsplit (url )
    return p .scheme +'://'+p .netloc +p .path 

def _parse_jce_playlist_segments (text :str ,base_url :str )->list :
    segs ,dur ,pdt =([],6.0 ,'')
    for line in text .splitlines ():
        line =line .strip ()
        if line .startswith ('#EXTINF:'):
            try :
                dur =float (line [len ('#EXTINF:'):].split (',')[0 ])
            except ValueError :
                dur =6.0 
        elif line .startswith ('#EXT-X-PROGRAM-DATE-TIME:'):
            pdt =line [len ('#EXT-X-PROGRAM-DATE-TIME:'):]
        elif line and (not line .startswith ('#')):
            segs .append ((dur ,pdt ,urllib .parse .urljoin (base_url ,line )))
            pdt =''
    return segs

def jce_fetch (ch ,is_foreground :bool =False ):
    headers =_jce_playlist_headers ()
    cancel_check =(lambda :not ch .has_live_client ())if is_foreground else None
    for attempt in range (2 ):
        now_f =time .time ()
        with ch .lock :
            cached_url =ch .jce_m3u8_url
            soft_exp =ch .jce_url_soft_expire
            hard_exp =ch .jce_url_hard_expire
        can_reuse =bool (cached_url )and (
            now_f <soft_exp
            or (now_f <hard_exp and (not is_foreground )and global_jce_gate .cooldown_remaining ()>0.0 )
        )
        if can_reuse and attempt ==0 :
            m3u8_url =cached_url
            used_cached =True
        else :
            now_i =int (now_f )
            m3u8_url =jce_timeshift_url (
                ch .pid ,ch .sid ,
                now_i -JCE_LIVE_PAST_SEC ,now_i +JCE_LIVE_FUTURE_SEC ,
                ch .defn ,is_foreground =is_foreground ,cancel_check =cancel_check ,
            )
            with ch .lock :
                ch .jce_m3u8_url =m3u8_url
                ch .jce_url_soft_expire =now_f +JCE_LIVE_SOFT_TTL_SEC
                ch .jce_url_hard_expire =now_f +JCE_LIVE_HARD_TTL_SEC
            used_cached =False
        last_err =None
        for cand in _jce_playback_candidates (m3u8_url ):
            try :
                req =urllib .request .Request (cand ,headers =headers )
                with urllib .request .urlopen (req ,timeout =6 )as r :
                    text =r .read ().decode ('utf-8','replace')
                    final_url =r .geturl ()or cand
                segs =_parse_jce_playlist_segments (text ,final_url )
                if not segs :
                    last_err =RuntimeError ('empty playlist')
                    continue
                if cand !=m3u8_url :
                    with ch .lock :
                        if ch .jce_m3u8_url ==m3u8_url :
                            ch .jce_m3u8_url =cand
                return segs
            except Exception as e :
                last_err =e
        if used_cached :
            with ch .lock :
                if ch .jce_m3u8_url ==cached_url :
                    ch .jce_m3u8_url =''
                    ch .jce_url_soft_expire =0.0
                    ch .jce_url_hard_expire =0.0
            continue
        if last_err :
            raise last_err
    raise RuntimeError ('jce playlist fetch failed')
def defn_label (defn ):
    d =(defn or '').strip ().lower ()
    if d =='fhd':
        return '1080p'
    if d =='shd':
        return '720p'
    return defn or '1080p'
def jce_refresh (ch ,is_foreground :bool =False ):
    # 设备协议未就绪（如模拟器 cloud 注册拿不到 guid）且 tlivecloud 直播分片
    # 已被实测判死时，直接抛错让 refresh_once 的移动端兜底切到 bkliveinfo，
    # 避免 JCE 模式频道（如 cctv13）在「列表就绪但分片 403」里永久空转。
    # 设备协议就绪的设备（真机）不受影响，仍走高码率设备协议。
    if (not resolver_ready ()) and time .time ()<_TLIVECLOUD_TS_DEAD_UNTIL :
        raise RuntimeError ('jce 1080p ts route dead (tlivecloud 403)')
    segs =jce_fetch (ch ,is_foreground =is_foreground )
    with ch .lock :
        added =0 
        is_init =not ch .order 
        if is_init :
            for _ ,pdt ,url in segs :
                k =seg_key (url ,pdt )
                if k not in ch .seen_keys :
                    ch .seen_keys .append (k )
            init_segs =segs [-25 :]if len (segs )>25 else segs 
            for dur ,pdt ,url in init_segs :
                key =seg_key (url ,pdt )
                ch .seq +=1 
                ch .segments [key ]=[ch .seq ,dur ,pdt ,url ]
                ch .order .append (key )
                added +=1 
                if pdt :
                    ch .last_pdt =pdt 
        else :
            for dur ,pdt ,url in segs :
                if pdt and ch .last_pdt and pdt <=ch .last_pdt :
                    continue 
                key =seg_key (url ,pdt )
                if key in ch .segments :
                    ch .segments [key ][3 ]=url 
                    continue 
                if key in ch .seen_keys :
                    continue 
                ch .seen_keys .append (key )
                ch .seq +=1 
                ch .segments [key ]=[ch .seq ,dur ,pdt ,url ]
                ch .order .append (key )
                if pdt :
                    ch .last_pdt =pdt 
                added +=1 
        while len (ch .order )>MAX_SEGS :
            ch .segments .pop (ch .order .popleft (),None )
        ch .last_error =''
    if is_init and added :
        log (f'[{ch .slug }] {defn_label (ch .defn )} 备用流缓冲就绪 ({len (ch .segments )} 片)')
    return True 
def wrap_bk_playlist_ts_urls (playlist :str ,base_url :str )->str :
    """移动端：把 bk 播放列表里的分片地址改写为本机 /proxy.ts。
    播放器直连上游 CDN 时，电视/模拟器出口 IP 可能被风控返回 403；
    改写后由本地内核用已注册的鉴权头请求上游，播放器只访问 127.0.0.1。"""
    origin =f'http://127.0.0.1:{server_port }'
    out =[]
    for line in _rs_lines (playlist ):
        stripped =line .strip ()
        if not stripped or stripped .startswith ('#'):
            out .append (line )
            continue
        try :
            abs_url =urllib .parse .urljoin (base_url ,stripped )
            parts =urllib .parse .urlsplit (abs_url )
        except ValueError :
            out .append (line )
            continue
        if is_ts_url (abs_url )and parts .scheme in ('http','https')and parts .netloc :
            token =base64 .urlsafe_b64encode (abs_url .encode ('utf-8')).rstrip (b'=').decode ('ascii')
            out .append (f"{origin }/proxy.ts?={token }")
        else :
            out .append (line )
    return '\n'.join (out )+'\n'
# 地址族临时拉黑：取址两栈都失败（网络层不通，非上游 403）时记录该族的下次
# 可用时刻。部分盒子有全局 IPv6 地址、内核也选得出默认路由，但运营商侧 IPv6
# 实际不通，IPv6 取址每条流干等连接超时（实测 3.8s），吃掉前台等待窗口导致
# 央视超时。按「实际失败」驱动退避比静态判断地址/路由更可靠，5 分钟后自动
# 重试该族，网络恢复后能回到 IPv6 优先。
_BK_FAMILY_DOWN ={}
_BK_FAMILY_DOWN_TTL =300.0 
def probe_ipv6_egress ():
    """启动时后台探测 IPv6 出口是否真的可用（有地址≠能连通）。
    部分盒子有全局 IPv6 地址、内核也选得出默认路由，但运营商侧不通，
    TCP 连接必超时。用一次短超时的真实连接判定，不通就预拉黑 IPv6，
    让首个频道请求直接走 IPv4，避免冷启动第一条流白等 9s 撞加载超时。
    不影响主流程：探测在后台线程做，失败只拉黑、不抛异常。
    """
    try :
        # 先确认有全局 IPv6 地址，没有就无需探测
        has_v6 =False 
        with open ('/proc/net/if_inet6')as f :
            for line in f :
                p =line .split ()
                if len (p )>=6 and p [3 ]=='00'and p [5 ]!='lo':
                    has_v6 =True 
                    break
        if not has_v6 :
            return False 
        infos =socket .getaddrinfo ('bkliveinfo.ysp.cctv.cn',443 ,socket .AF_INET6 ,socket .SOCK_STREAM )
        for _fam ,_typ ,_proto ,_canon ,sa in infos :
            s =socket .socket (socket .AF_INET6 ,socket .SOCK_STREAM )
            s .settimeout (1.5 )
            try :
                s .connect (sa )
                return True 
            except OSError :
                pass 
            finally :
                s .close ()
    except Exception :
        pass 
    # 启动探测判定为「出口不可达」是设备网络层的稳定属性（典型：有全局 IPv6
    # 地址但没有默认路由，运营商侧根本不通），不像取址偶发失败那样会自行恢复。
    # 因此拉黑到本进程结束（用一个很远的哨兵时间），避免 300s TTL 到期后
    # 又每 5 分钟复活一次、每条流白等 4~5s —— 这正是「卫视偶尔很慢/超时」的根因。
    _BK_FAMILY_DOWN ['6']=time .time ()+86400.0 *365.0 
    log ('[网络] 启动探测：IPv6 出口不可达，本次运行取址只走 IPv4')
    return False 

def _bk_family_order ():
    """取址/拉取用哪个出口地址族，IPv6 优先。
    设备自己拿到的 IPv6 是固定地址；IPv4 往往是共享地址池，一旦被上游标记，
    同一 CDN 节点会出现「IPv4 403 / IPv6 200」（实测：同一时刻、同一节点、
    同一 TLS 栈，强制 IPv4 两条地址全 403，强制 IPv6 全 200）。
    没有全局 IPv6 地址、或该族刚被实测不通（_BK_FAMILY_DOWN）时只走 IPv4，
    省掉一次注定超时的取址。
    """
    has_v6 =False 
    try :
        with open ('/proc/net/if_inet6')as f :
            for line in f :
                parts =line .split ()
                # 格式：地址 接口序号 前缀长度 作用域 标志 接口名；作用域 00 = 全局
                if len (parts )>=6 and parts [3 ]=='00'and parts [5 ]!='lo':
                    has_v6 =True 
                    break
    except Exception :
        pass
    now =time .time ()
    # 清掉过期的拉黑记录，网络恢复后自动重新启用该族
    for _f in list (_BK_FAMILY_DOWN ):
        if now >=_BK_FAMILY_DOWN [_f ]:
            _BK_FAMILY_DOWN .pop (_f ,None )
    if has_v6 and '6'not in _BK_FAMILY_DOWN :
        return ('6','4')
    return ('4',)
# 频道级 403 退避：播放列表被上游拒绝后，按次数逐级拉长重试间隔。
# 播放器每秒轮询会把「取址→403」放大成请求风暴（日志里能到 2~4 请求/秒），
# 既拿不到列表，又可能延长上游的限制窗口，所以这里直接挡住重复取址。
# 间隔刻意取短：实测拒绝窗口常常只有几十秒，退避到 5 分钟会让用户以为频道坏了；
# 12/25/45/90 秒既挡住风暴，又能在窗口过去后很快自动恢复。
_BK_403_UNTIL ={}
_BK_403_COUNT ={}
_BK_403_BACKOFF =(12.0 ,25.0 ,45.0 ,90.0 )
# 直播取址被拒过的频道，短时间内直接按时移直播（带 20s 回看偏移）取址，
# 避免每次切台都先撞 4 条 403 再回退，既慢又可能加深上游限制。
# 记忆必须带过期时间：上游恢复后要能回到纯直播地址。
_BK_TIMESHIFT_LIVE ={}
_BK_TIMESHIFT_LIVE_TTL =1800.0 
# 播放列表「不前进」检测：时移直播会话会被上游在创建几分钟后冻结——列表请求
# 仍然 200「成功」，但窗口（MEDIA-SEQUENCE/PDT）不再前进，播放器播完这 20 多秒
# 就停在最后一帧（画面静止），且因为每次都算成功，永远不会触发任何报错/换源。
# 记录每频道最近一次列表标记与连续未前进次数，连续 3 次没变就判定会话已死，
# 强制按「直播地址被拒」同款路径重建时移直播会话（重新签 playbacktime=now-20）。
_BK_STALE_PL ={}
def bk_refresh (ch ):
    # bk m3u8 URL 带 svrtime 签名，有效期极短（实测约 1-2 秒！），
    # 必须「生成后立即拉取」，绝不能缓存 URL 或在中间插入限流延迟，
    # 否则 URL 到你手里时已过期 -> 403。
    # 每轮都调 bk_playurls 拿全新地址，立刻用 curl/http.client 拉，全部地址都试。
    last_err =''
    _rebuild_timeshift =False
    bk_hdrs ={}
    # 频道级 403 退避：播放列表被上游连续拒绝时，播放器每秒的重试会变成
    # 「取址→403」风暴，既没用又可能延长限制窗口。这里直接挡住后续重试。
    gate =_BK_403_UNTIL .get (ch .slug ,0.0 )
    if time .time ()<gate :
        raise RuntimeError ('上游 403，%d 秒后再试'%int (gate -time .time ()))
    # 出口地址族顺序：IPv6 优先。设备自身拿到的 IPv6 是固定地址；宽带 IPv4 多为
    # 运营商 CGNAT 共享地址，被上游标记后同一节点会出现「IPv4 403 / IPv6 200」
    # （已实测：同一时刻、同一节点、同一 TLS 栈，强制 IPv4 两条地址全 403，
    # 强制 IPv6 全 200）。取址与拉取必须同族，签权绑定在取址源地址族上。
    for fam in _bk_family_order ():
        for attempt in range (2 ):
            try :
                _pt =max (1 ,int (time .time ())-20 )if time .time ()<_BK_TIMESHIFT_LIVE .get (ch .slug ,0 )else 0 
                urls ,bk_hdrs =bk_urls_direct_safe (ch .sid ,ch .pid ,ch .defn ,family =fam ,playbacktime =_pt )
            except Exception as e :
                last_err ='playurls[IPv%s]: %s'%(fam ,e )
                break
            # 取址返回的 http_header（UID 等）必须与播放地址配套使用。
            # 新版上游把它当作播放凭证的一部分，缺失时列表必 403，
            # 且两条地址族都会中招，很容易被误判成 IP 被封。
            pl_headers ={'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'}
            for _hk ,_hv in (bk_hdrs or {}).items ():
                pl_headers [_hk ]=_hv 
            if not urls :
                last_err ='playurls[IPv%s]: empty'%fam
                break
            with ch .lock :
                ch .bk_urls =urls
                ch .bk_urls_time =time .time ()
            # 记录本轮是否「所有地址都被上游明确拒绝」：全是拒绝说明这个出口不行，
            # 换地址族还有机会，原地重取同族地址只会重复被拒。
            rejected_all =True
            for u in urls :
                # 立即拉取，不插入任何等待。Android 上 _http_fetch_text 内部走系统
                # HTTP 栈（OkHttp），桌面无桥时才回落 curl/http.client。
                pl =None
                rejected =False
                try :
                    # 拉取必须用**本次取址真正用的族**（fam）。以前这里读全局
                    # _BK_SIGN_FAMILY，一旦它停留在上一族的取值，就会出现
                    # 「取址 IPv6、拉取 IPv4」的错配，而错配必 403。
                    pl ,_ =_http_fetch_text (u ,pl_headers ,8 ,family =fam )
                except Exception as e :
                    err_txt =str (e )
                    # 401/403/451 是上游明确拒绝，重试同一频道只会重复被拒；
                    # 超时、连接中断这类网络故障则保留原有的多轮重试。
                    # 注意：HTTPError 的字符串是 "HTTP Error 403: Forbidden"，
                    # 旧代码判 'HTTP 403' 永远匹配不上，导致「明确拒绝」这条分支
                    # 从未生效（不换族、不退避、不记录），失败后靠后台循环每 5 秒
                    # 重撞一次，形成请求风暴。这里按状态码判定，并兼容旧文案。
                    _code =int (getattr (e ,'code',0 )or 0 )
                    rejected =( _code in (401 ,403 ,451 )
                        or 'HTTP 403'in err_txt or 'HTTP Error 403'in err_txt 
                        or 'HTTP 401'in err_txt or 'HTTP Error 401'in err_txt 
                        or 'HTTP 451'in err_txt or 'HTTP Error 451'in err_txt )
                    last_err ='fetch: HTTP %d'%_code if _code else 'fetch: %s'%err_txt [:50 ]
                    # 播放地址有效期只有约 10 秒，打印地址年龄便于判断是不是"取址太慢导致过期"
                    _sv =query_param (u ,'svrtime')
                    if _sv :
                        try :
                            _age =time .time ()-float (_sv )
                            if _age >5.0 :
                                log (f'[{ch .slug }] 播放地址已存在 {_age :.1f}s（CDN 容忍约 10s）',min_interval =15.0 )
                        except (TypeError ,ValueError ):
                            pass
                    pl =None
                if not pl or '#EXTM3U'not in pl :
                    if not rejected :
                        rejected_all =False
                    continue
                # 播放列表不前进检测（必须在 wrap 前对上游原文做标记）：
                # 取 MEDIA-SEQUENCE + 首个 PDT 作为窗口标记，连续 3 次
                # 与上次完全相同即判定时移会话已冻结，跳出本轮去重建取址。
                _m_seq =_m_pdt =''
                for _ln in pl .split ('\n')[:8 ]:
                    if _ln .startswith ('#EXT-X-MEDIA-SEQUENCE:')and not _m_seq :
                        _m_seq =_ln 
                    elif _ln .startswith ('#EXT-X-PROGRAM-DATE-TIME:')and not _m_pdt :
                        _m_pdt =_ln 
                if _m_seq or _m_pdt :
                    _marker =(_m_seq ,_m_pdt )
                    _prev ,_cnt =_BK_STALE_PL .get (ch .slug ,('', 0 ))
                    if _prev ==_marker :
                        _cnt +=1 
                    else :
                        _cnt =0 
                    _BK_STALE_PL [ch .slug ]=(_marker ,_cnt )
                    if _cnt >=3 :
                        _BK_STALE_PL .pop (ch .slug ,None )
                        log (f'[{ch .slug }] 播放列表连续 {_cnt } 次不前进，时移会话疑似冻结，重建取址',min_interval =30.0 )
                        last_err ='stale playlist: window not advancing'
                        _rebuild_timeshift =True
                        break
                # 注意：列表里的 #EXT-X-KEY:METHOD=SM4-CBC 标签不代表分片一定加密——
                # 实测上游对取址会话返回的 ts 仍是明文（0x47 同步字节），Media3
                # 会忽略不支持的 KEY 标签正常播放，故此处不做 DRM 拦截。
                # tlivecloud 直播分片死亡窗口激活时，引用该 host 的直播列表即使
                # 200 也拿不到分片：跳过直播地址、直接转时移路由（分片正常）。
                if (time .time ()<_TLIVECLOUD_TS_DEAD_UNTIL
                        and re .search (r'(?<!bk)tlivecloud-playback-cdn',pl ,re .IGNORECASE )):
                    _BK_TIMESHIFT_LIVE [ch .slug ]=time .time ()+_BK_TIMESHIFT_LIVE_TTL 
                    last_err ='live playlist ts host tlivecloud-playback-cdn 403'
                    continue
                if MOBILE_BK_PRIMARY :
                    pl =wrap_bk_playlist_ts_urls (pl ,u )
                with ch .lock :
                    ch .bk_playlist =pl
                    ch .last_error =''
                _BK_403_UNTIL .pop (ch .slug ,None )
                _BK_403_COUNT .pop (ch .slug ,None )
                if not _pt :
                    _BK_TIMESHIFT_LIVE .pop (ch .slug ,None )
                    _BK_STALE_PL .pop (ch .slug ,None )
                # 成功也记一行：否则日志里只有 403，看不出"什么时候恢复的"，
                # 也没法和失败时间点对齐判断窗口长度。
                log (f'[{ch .slug }] 1080p 播放列表就绪 (IPv{fam}, {len (pl )}B)',min_interval =5.0 )
                return True
            if _rebuild_timeshift :
                break
            if urls and rejected_all :
                for u in urls :
                    _bk_mark_host_rejected (u )
                log (f'[{ch .slug }] IPv{fam} 出口的播放列表被上游拒绝，换地址族重试',min_interval =30.0 )
                break
            # 非拒绝类失败（超时/断流）：同族再取一次新地址重试
        if _rebuild_timeshift :
            break
    # 纯直播取址（playbacktime=0）签出的地址也可能被上游整体拒绝。
    # 新版上游的做法是带一个很短的回看偏移重新取址，得到「时移直播」地址；
    # 它与回看链路同源，取址/拉取规则一致，仍是直连，不是中转。
    if _rebuild_timeshift or '403'in last_err or '401'in last_err or '451'in last_err :
        if not _rebuild_timeshift :
            log (f'[{ch .slug }] 直播地址被拒，尝试时移直播地址（回退偏移 20s）',min_interval =10.0 )
        for fam in _bk_family_order ():
            try :
                ts_urls ,ts_hdrs =bk_urls_direct_safe (ch .sid ,ch .pid ,ch .defn ,family =fam ,playbacktime =max (1 ,int (time .time ())-20 ))
            except Exception as e :
                last_err ='timeshift playurls[IPv%s]: %s'%(fam ,str (e )[:60 ])
                continue 
            ts_pl_headers ={'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'}
            for _k ,_v in (ts_hdrs or {}).items ():
                ts_pl_headers [_k ]=_v 
            for u in ts_urls :
                pl =None 
                try :
                    pl ,_ =_http_fetch_text (u ,ts_pl_headers ,8 ,family =fam )
                except Exception as e :
                    last_err ='timeshift fetch[IPv%s]: %s'%(fam ,str (e )[:60 ])
                if not pl or '#EXTM3U'not in pl or '#EXTINF:'not in pl :
                    continue
                # 时移列表若同样引用死亡窗口内的 tlivecloud 分片 host，跳过
                # （整条路由都拿不到分片时别把坏列表交给播放器）
                if (time .time ()<_TLIVECLOUD_TS_DEAD_UNTIL 
                        and re .search (r'(?<!bk)tlivecloud-playback-cdn',pl ,re .IGNORECASE )):
                    last_err ='timeshift playlist ts host tlivecloud-playback-cdn 403'
                    continue
                if MOBILE_BK_PRIMARY :
                    pl =wrap_bk_playlist_ts_urls (pl ,u )
                with ch .lock :
                    ch .bk_playlist =pl 
                    ch .last_error =''
                _BK_403_UNTIL .pop (ch .slug ,None )
                _BK_403_COUNT .pop (ch .slug ,None )
                _BK_TIMESHIFT_LIVE [ch .slug ]=time .time ()+_BK_TIMESHIFT_LIVE_TTL 
                log (f'[{ch .slug }] 时移直播播放列表就绪 (IPv{fam}, {len (pl )}B)',min_interval =10.0 )
                return True 
    ch .bk_urls =[]
    ch .bk_urls_time =0
    if '403'in last_err or '401'in last_err or '451'in last_err :
        n =_BK_403_COUNT .get (ch .slug ,0 )+1 
        _BK_403_COUNT [ch .slug ]=n 
        wait =_BK_403_BACKOFF [min (n -1 ,len (_BK_403_BACKOFF )-1 )]
        _BK_403_UNTIL [ch .slug ]=time .time ()+wait 
        log (f'[{ch .slug }] 播放列表被上游拒绝，{int (wait )}s 内不再重复取址',min_interval =10.0 )
        # 接入全局保护：短时间内多个不同频道都被拒，说明这个出口整体被限流，
        # 继续换频道试只会加深限制（实测拒绝会从个别频道扩散到整批卫视）。
        _bk_note_soft_limit (ch .slug )
    # 失败留痕：之前只有播放器侧的 2004，网关侧看不出是哪一层失败、
    # 有没有带上取址返回的鉴权头，定位只能靠猜。
    log (f'[{ch .slug }] 取址/列表失败: {last_err [:100 ]} | 鉴权头={"有"if bk_hdrs else "无"} | 地址族序={_bk_family_order ()}',min_interval =5.0 )
    raise RuntimeError (last_err [:120 ]or 'bk playlist failed')
def refresh_once (ch ,is_foreground :bool =False ,jce_only :bool =False ):
    try :
        # jce_only：仅供启动预热使用。只解析设备协议（高码率/4K）频道，且失败不做
        # bk 回退。原因：1080p 的 bk 通道在当前网络下稳定 403，预热它只会白烧请求、
        # 积累风控（实测启动瞬间几十次 403 就是这么来的）。
        if jce_only and (ch .slug not in active_backend_channels or ch .mode =='bk'):
            return False 
        # 移动端：非设备频道统一以 bk 为主路（JCE 在电视端易返回空 m3u8），
        # 用模块级标志而非遍历缓存，保证懒加载创建的频道也生效。
        if MOBILE_BK_PRIMARY and ch .slug not in active_backend_channels :
            ch .mode ='bk'
            ok =bk_refresh (ch )
        elif ch .mode =='bk':
            ok =bk_refresh (ch )
        else :
            try :
                ok =jce_refresh (ch ,is_foreground =is_foreground )
            except DeadHostError :
                if jce_only :
                    return False
                ch .mode ='bk'
                log (f'[{ch .slug }] JCE 域名受限，自动切换 bkliveinfo 备用通道',min_interval =10.0 )
                ok =bk_refresh (ch )
            except Exception as jce_err :
                # 移动端兜底：JCE 在电视端易被限/空 m3u8，任何失败都回退 bk，
                # 避免高码率降级 1080p 时因 JCE 空列表僵死 2004。
                if MOBILE_BK_PRIMARY and not jce_only :
                    log (f'[{ch .slug }] JCE 刷新失败({str (jce_err )[:40]})，回退 bkliveinfo',min_interval =10.0 )
                    ch .mode ='bk'  # build_playlist 依据 mode 取 bk_playlist
                    ok =bk_refresh (ch )
                elif jce_only :
                    # 预热阶段 JCE 不可用就放弃，不留 bk 请求（避免风控）
                    return False 
                else :
                    raise 
        if ok :
            ch .last_ok =time .time ()
        return ok 
    except JceClientDisconnected :
        return False
    except Exception as e :
        ch .last_error =('%s: %s'%(type (e ).__name__ ,e ))[:120 ]
        ch .last_fail_time =time .time ()
        log (f'[{ch .slug }] {defn_label (ch .defn )} 刷新异常: {ch .last_error }',min_interval =15.0 )
        return False 
def _prefetch_channel_segments (ch ):
    """把频道最新播放列表里的分片提前拉进 RAM 缓存（每频道单飞，不阻塞刷新循环）。

    播放器取分片都带 Range，若无预取，每片都要在转发路径上现拉上游
    （实测 2.6~3.5s/片，而片长仅 4s，播放器永远追不上实时 -> 画面静止；
    真机链路上游截断更严重时每片更慢）。预取请求不带 Range，走转发路径
    的缓存写入分支（含截断续传补全），播放器随后取片时直接命中 RAM 缓存。
    """
    def _run ():
        try :
            pl =getattr (ch ,'last_built_playlist','') or ''
            if '/proxy.ts?=' not in pl :
                return
            # 播放器已离开该频道就不再白拉流量（后台刷新循环仍会跑，但不预取）
            if time .time ()-ch .last_access >REFRESH_INTERVAL *2 :
                return
            tokens =re .findall (r'/proxy\.ts\?=([A-Za-z0-9]+)',pl )
            if not tokens :
                return
            # 跳过列表末尾 2 片：时移滑动窗口里最年轻的上游可能还没写完，
            # 立即拉会四族 403（播放器自然滞后从不踩这坑）。等下轮列表
            # 刷新后它们变「成熟」再预取。
            if len (tokens )>2 :
                tokens =tokens [:-2 ]
            _opener =urllib .request .build_opener (urllib .request .ProxyHandler ({}))
            _pf_deadline =time .time ()+25.0
            _pf_new =0
            for tok in tokens :
                if time .time ()>_pf_deadline :
                    break
                try :
                    real_url =decode_proxy_ts_url (tok )
                except Exception :
                    continue
                if global_ts_cache .get (_seg_stable_key (real_url ))is not None :
                    continue
                try :
                    _r =_opener .open (f'http://127.0.0.1:{int (server_port )}/proxy.ts?={tok }',timeout =15 )
                    _r .read ()
                    _r .close ()
                    _pf_new +=1
                except Exception :
                    pass
                time .sleep (0.1)
            if _pf_new :
                log (f'[{ch .slug }] 分片预取 {_pf_new } 片入缓存',min_interval =30.0 )
        except Exception :
            pass
    if getattr (ch ,'_prefetching',False ):
        return
    ch ._prefetching =True
    def _fin ():
        ch ._prefetching =False
    _t =threading .Thread (target =lambda :(_run (),_fin ()),daemon =True )
    _t .start ()
def refresh_loop (ch ):
    log (f'[{ch .slug }] {defn_label (ch .defn )} 后台拉取启动 [{ch .mode }]',min_interval =10.0 )
    fails =0 
    if time .time ()-ch .last_ok <REFRESH_INTERVAL :
        build_playlist (ch ,holdback =True )
        _prefetch_channel_segments (ch )
        time .sleep (REFRESH_INTERVAL )
    while time .time ()-ch .last_access <IDLE_TIMEOUT :
        ok =refresh_once (ch ,is_foreground =False )
        if ok :
            build_playlist (ch ,holdback =True )
            _prefetch_channel_segments (ch )
        fails =0 if ok else fails +1 
        time .sleep (REFRESH_INTERVAL if fails <3 else 30 )
    log (f'[{ch .slug }] 空闲超时，已停止后台拉取',min_interval =10.0 )
def ensure_channel (ch ):
    now =time .time ()
    ch .last_access =now 
    wait_only =False 
    with ch .lock :
        if ch ._starting :
            wait_only =True 
        else :
            thread_dead =ch .thread is None or not ch .thread .is_alive ()
            # bk 直播窗口只有 3~5 片（约 9~25s）。后台刷新一旦失败，
            # 旧 bk_playlist 会被 build_playlist 反复重新打上「刚生成」时间戳，
            # 播放器拿到的窗口永远不前进 -> 画面卡住，切台强制刷新才恢复。
            # 因此对 bk 频道单独收紧同步刷新阈值；刷新单飞(coalesce)不会打爆上游。
            bk_too_old =ch .mode =='bk'and now -ch .last_ok >30.0 
            cache_stale =now -ch .last_ok >IDLE_TIMEOUT or (not ch .segments and (not ch .bk_playlist ))
            if cache_stale :
                ch .segments .clear ()
                ch .order .clear ()
                ch .seen_keys .clear ()
                ch .last_pdt =''
                ch .bk_playlist =''
                need_fetch =True 
            else :
                # bk 只补刷新，不清空已有列表：刷新失败时至少还能给播放器
                # 一个短暂兜底窗口，而不是直接报错。
                need_fetch =bk_too_old 
            if need_fetch or thread_dead :
                ch ._starting =True 
            else :
                return 
    if wait_only :
        # 等待窗口覆盖「取址(系统栈失败回退约3.4s) + 拉列表(约3s)」≈6.4s 的单次刷新，
        # 取 8s：正常网络下前台能等到本次刷新完成直接出列表；网络不通时 8s 即返回，
        # 交给播放器 4 次 IO 重试(0/3/6/9s) + 60s 快速失败分支，不干等、不撞 30s 加载超时。
        # 曾用 12s：网络不通时每次都等满 12s，叠加播放器重试直接撞超时且明显拖慢首播。
        coalesce_refresh (ch .slug ,lambda :refresh_once (ch ,is_foreground =True ),timeout =8.0 )
        return 
    try :
        if need_fetch :
            # 同步刷新等待窗口同样取 8s，理由见上面 wait_only 分支。
            coalesce_refresh (ch .slug ,lambda :refresh_once (ch ,is_foreground =True ),timeout =8.0 )
        with ch .lock :
            has_data =bool (ch .segments or ch .bk_playlist )
        if thread_dead and has_data :
            ch .thread =threading .Thread (target =refresh_loop ,args =(ch ,),daemon =True )
            ch .thread .start ()
    finally :
        with ch .lock :
            ch ._starting =False 
def build_playlist (ch ,holdback :bool =True ):
    with ch .lock :
        if ch .mode =='bk':
            res =ch .bk_playlist or None 
            if res and time .time ()-ch .last_ok <=30.0 :
                ch .last_built_playlist =res 
                ch.last_built_source = 'bk'
                ch .last_built_time =time .time ()
                return res 
            # 上游刷新已超过 30s 没成功：不能再把旧窗口标成"新鲜"交给播放器。
            # 返回 None 让请求方走同步刷新/503 路径，避免卡在不再推进的窗口上。
            return None 
        keys =list (ch .order )[-15 :]
        segs =[ch .segments [k ]for k in keys if k in ch .segments ]
    if not segs :
        return None 
    # 同 bk：上游超过 30s 没成功刷新时，不能把旧分片窗口重新标成"新鲜"
    # 交给播放器（否则窗口静止 -> 卡住，且切台才恢复）。
    if time .time ()-ch .last_ok >30.0 :
        return None 
    if holdback and len (segs )>=4 :
        display_segs =segs [:-1 ]
    else :
        display_segs =segs 
    target =max (6 ,max ((int (s [1 ]+0.5 )for s in display_segs )))
    out =['#EXTM3U','#EXT-X-VERSION:3','#EXT-X-TARGETDURATION:%d'%target ,'#EXT-X-MEDIA-SEQUENCE:%d'%display_segs [0 ][0 ]]
    for _ ,dur ,pdt ,url in display_segs :
        if pdt :
            out .append ('#EXT-X-PROGRAM-DATE-TIME:'+pdt )
        out .append ('#EXTINF:%.3f,'%dur )
        out .append (url )
    res ='\n'.join (out )+'\n'
    with ch .lock :
        ch .last_built_playlist =res 
        ch.last_built_source = 'jce'
        ch .last_built_time =time .time ()
    return res 
def trigger_background_refresh (ch ):
    with _inflight_lock :
        if ch .slug in _inflight_refresh :
            return 
    def _do ():
        if refresh_once (ch ):
            build_playlist (ch ,holdback =True )
    threading .Thread (target =coalesce_refresh ,args =(ch .slug ,_do ),daemon =True ).start ()
CHANNEL_MAP :dict [str ,Channel ]={c [0 ]:Channel (*c )for c in DEFAULT_CHANNELS }
FORCE_BK ={'cctv11','cctv12','cctv14','cctv15','cctv16','cctv17','cctvfyjc','cctvdyjc','cctvhjjc'}
for _s in FORCE_BK :
    if _s in CHANNEL_MAP :
        CHANNEL_MAP [_s ].mode ='bk'
server_port :int =8767 
server_start_time =time .time ()
resolver :Resolver |None =None 
_resolver_ready :bool =False 
_resolver_lock =threading .Lock ()
def resolver_ready ()->bool :
    with _resolver_lock :
        return _resolver_ready 
def set_resolver_ready (ready :bool )->None :
    global _resolver_ready 
    with _resolver_lock :
        _resolver_ready =ready 
_last_channel_request :dict [str ,float ]={}
_last_channel_request_lock =threading .Lock ()
def get_channel_instance (slug :str )->Channel |None :
    slug =normalize_channel (slug )
    canonical =ALIAS_MAP .get (slug ,slug )
    if canonical in CHANNEL_MAP :
        return CHANNEL_MAP [canonical ]
    meta =global_channel_dir .get_meta (canonical )
    if meta :
        ch =Channel (meta ['slug'],meta ['name'],meta ['sid'],meta ['pid'],meta ['defn'])
        if canonical in FORCE_BK :
            ch .mode ='bk'
        CHANNEL_MAP [canonical ]=ch 
        return ch 
    return None 
engine_port =8787 
# Android/移动端：非设备频道以 bk 为主路（JCE 在电视端易被限/空 m3u8）。
# start_server 中置 True；桌面 main() 保持 False 走内核默认 JCE 主路。
MOBILE_BK_PRIMARY =False 
ALLOWED_ENGINE_PROXY_SUFFIXES =('.cctv.cn','.cctv.com','.cctvpic.com','.citvc.com','.yangshipin.cn','.cntv.cn','.cntv.com','.myqcloud.com','.qqlive.com','.gtimg.cn','.smtcdns.net','.smtcdns.com','.tcdnlive.com','.alicdn.com','.alikunlun.com','.wscdns.com','.chinanetcenter.com','.bdydns.com','.ksyungslb.com','.ks-cdn.com')
def _is_safe_engine_proxy_url (target :str ,_depth :int =0 )->bool :
    if _depth >2 :
        return False 
    try :
        parsed =urllib .parse .urlsplit (target )
    except ValueError :
        return False 
    if parsed .scheme not in ('http','https'):
        return False 
    host =(parsed .hostname or '').lower ()
    if not host :
        return False 
    if host in ('127.0.0.1','localhost'):
        if parsed .port !=engine_port or not parsed .path .startswith ('/segment'):
            return False 
        qs =urllib .parse .parse_qs (parsed .query )
        inner =qs .get ('url',[None ])[0 ]
        return bool (inner )and _is_safe_engine_proxy_url (inner ,_depth +1 )
    return any ((host ==s [1 :]or host .endswith (s )for s in ALLOWED_ENGINE_PROXY_SUFFIXES ))
def fetch_upstream_engine_playlist (canonical :str ,host :str ,proto :str ='http')->str |None :
    global engine_port 
    scheme =proto if proto in ('http','https')else 'http'
    for u in (f'http://127.0.0.1:{engine_port }/live/{canonical }.m3u8',f'http://127.0.0.1:{engine_port }/{canonical }.m3u8'):
        try :
            req =urllib .request .Request (u ,headers ={'User-Agent':UA })
            with urllib .request .urlopen (req ,timeout =10.0 )as resp :
                if resp .status ==200 :
                    text =resp .read ().decode ('utf-8',errors ='ignore')
                    if '#EXTM3U'in text :
                        base_prefix =f'{scheme }://{host }/engine_proxy?url='
                        out_lines =[]
                        for line in text .splitlines ():
                            line_str =line .strip ()
                            if not line_str :
                                continue 
                            if line_str .startswith ('#'):
                                out_lines .append (line_str )
                            else :
                                if line_str .startswith ('http://')or line_str .startswith ('https://'):
                                    full_target =line_str 
                                else :
                                    full_target =urllib .parse .urljoin (u ,line_str )
                                out_lines .append (base_prefix +urllib .parse .quote (full_target ,safe =''))
                        return '\n'.join (out_lines )+'\n'
        except Exception :
            pass 
    return None 
class Handler (BaseHTTPRequestHandler ):
    server_version = f'ysp-live/{__version__}'
    def log_message (self ,fmt ,*args ):
        pass 
    def _send (self ,code ,body ,ctype ='text/plain; charset=utf-8',head_only =False ,extra_headers =None ):
        data =body .encode ('utf-8')if isinstance (body ,str )else body 
        try :
            self .send_response (code )
            self .send_header ('Content-Type',ctype )
            self .send_header ('Content-Length',str (len (data )))
            self .send_header ('Access-Control-Allow-Origin','*')
            self .send_header ('Cache-Control','no-cache, no-store, max-age=0')
            if extra_headers :
                for k ,v in extra_headers .items ():
                    self .send_header (k ,v )
            self .end_headers ()
            if not head_only :
                self .wfile .write (data )
        except (BrokenPipeError ,ConnectionResetError ):
            pass 
    def do_HEAD (self ):
        self .do_GET (head_only =True )
    def send_live_playlist(self, ch, source, playlist, head_only, cached=False):
        headers = {'X-SWR': 'HIT'} if cached else {}
        if ch.slug in active_backend_channels:
            scheme = self.headers.get('X-Forwarded-Proto', 'http').split(',')[0].strip().lower()
            origin = f"{scheme}://{self.headers.get('Host', f'localhost:{server_port}')}"
            with ch.lock:
                previous = ch.timeline.source
                source, playlist = ch.timeline.publish(source, playlist, self.live_request_started, origin)
                upgraded = previous in ('jce', 'bk', 'engine') and ch.timeline.source == 'device'
            if upgraded:
                log(f'[{ch.slug}] 直播播放列表已自动切换到高码率')
        headers['X-YSP-Source'] = source
        self._send(200, playlist, 'application/vnd.apple.mpegurl', head_only=head_only, extra_headers=headers)

    def do_GET (self ,head_only =False ):
        parts =urllib .parse .urlsplit (self .path )
        path =parts .path 
        catchup_times =parse_catchup_query (parts .query )
        if path in ('/','/index.html'):
            host =self .headers .get ('Host',f'localhost:{server_port }')
            text =(
            f"====================================================\n"
            f"ysp-live IPTV 直播网关运行中 (端口: {server_port })\n"
            f"📢 官方发布社区: {AUTHOR_COMMUNITY}\n"
            f"📢 官方发布频道: {AUTHOR_CHANNEL}\n"
            f"⚠️ 严正声明: 其他任何渠道均非作者发布！\n"
            f"====================================================\n\n"
            f"全频道订阅: http://{host }/all.m3u\n"
            f"系统健康度: http://{host }/health\n"
            f"实时诊断日志: http://{host }/diag\n"
            )
            self ._send (200 ,text ,'text/plain; charset=utf-8',head_only =head_only )
            return 
        if path =='/favicon.ico':
            fav ='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><text y=".9em" font-size="90">📺</text></svg>'
            self ._send (200 ,fav ,'image/svg+xml',head_only =head_only )
            return 
        if path =='/health':
            now =time .time ()
            sess =resolver .state .app_session if resolver else None 
            engine_ready =resolver_ready ()
            cache_info =global_ts_cache .stats ()
            active_slots =len ([s for s in (resolver .state .sessions .values ()if resolver else [])if s and resolver .app_session_fresh (s )])
            jce_cached_cnt =sum (1 for c in CHANNEL_MAP .values ()if c .jce_m3u8_url and now <c .jce_url_hard_expire )
            health_data ={
            "ok":True ,
            "version":__version__ ,
            "jce":{
            "protocol":"ios-50001",
            "cached_live_windows":jce_cached_cnt ,
            **global_jce_gate .stats (),
            },
            "author_community":AUTHOR_COMMUNITY ,
            "author_channel":AUTHOR_CHANNEL ,
            "notice":"其他渠道均非作者发布！",
            "uptime_sec":int (now -server_start_time ),
            "engine":{
            "ready":engine_ready ,
            "active_device_slots":active_slots ,
            "session_valid":bool (sess and resolver and resolver .app_session_fresh (sess )),
            "heartbeat_count":sess .heartbeat_count if sess else 0 ,
            "guid":sess .cloud_guid if sess else ""
            },
            "channels":len (global_channel_dir .unique_channels ()),
            "ts_cache":cache_info ,
            "routes":["/","/all.m3u","/diag","/health","/log","/<channel>.m3u8","/proxy.ts"]
            }
            self ._send (200 ,json .dumps (health_data ,ensure_ascii =False ,indent =2 ),'application/json; charset=utf-8',head_only =head_only )
            return 
        if path =='/catchup':
            # 客户端用来判断某频道是否支持时移回看：返回可回看频道的 slug 列表
            self ._send (200 ,json .dumps ({'ok':True ,'channels':sorted (TIMESHIFT_SUPPORTED )},ensure_ascii =False ),'application/json; charset=utf-8',head_only =head_only )
            return 
        if path =='/catchup_probe':
            # 判断某频道某时段能否真的取到回看流：上游可能受理请求却返回空地址，
            # 所以不能只凭「频道在支持列表里」就认定可回看。
            qs =urllib .parse .parse_qs (parts .query )
            slug =normalize_channel (qs .get ('ch',[''])[0 ]or '')
            ch =CHANNEL_MAP .get (ALIAS_MAP .get (slug ,slug ))
            if not ch :
                self ._send (404 ,'unknown channel\n',head_only =head_only )
                return 
            now_ts =int (time .time ())
            try :
                start_ts =int (qs .get ('start',[str (now_ts -3600 )])[0 ])
                end_ts =int (qs .get ('end',[str (now_ts )])[0 ])
            except ValueError :
                self ._send (400 ,'bad time\n',head_only =head_only )
                return 
            t0 =time .time ()
            catch_url =''
            err =''
            if slug in TIMESHIFT_SUPPORTED :
                try :
                    pl =fetch_bk_catchup_playlist (ch ,start_ts ,end_ts )
                    # 真正可用：拿到列表且里面有分片
                    catch_url ='ok'if ('#EXTINF:'in pl and '/proxy.ts?='in pl )else ''
                    if not catch_url :
                        err ='empty m3u8'
                except Exception as e :
                    err =('%s: %s'%(type (e ).__name__ ,e ))[:160 ]
            else :
                err ='该频道不在回看支持列表'
            payload ={'channel':slug ,'ok':bool (catch_url ),'error':err ,
                      'elapsed_ms':int ((time .time ()-t0 )*1000 )}
            log (f'[回看] 探测 {slug } {start_ts }~{end_ts } -> '
                 f"{'成功'if catch_url else '失败'}"
                 f"{('%s'%err )if err else ''} ({payload ['elapsed_ms' ]}ms)")
            self ._send (200 ,json .dumps (payload ,ensure_ascii =False )+'\n','application/json; charset=utf-8',head_only =head_only )
            return 
        if path =='/log':
            # APP「ysp-live 日志」页轮询此接口；返回 its expected JSON shape。
            # 对设备 GUID 等敏感字段脱敏，避免日志页泄露设备身份。
            import re as _re_log
            clean_lines =[]
            for _ln in list (global_log_ring )[-50 :]:
                _s =_re_log .sub (r'\033\[[0-9;]*m','',str (_ln ))
                _s =_re_log .sub (r'([0-9A-Fa-f ]{8}-[0-9A-Fa-f ]{4}-[0-9A-Fa-f ]{4}-[0-9A-Fa-f ]{4}-[0-9A-Fa-f ]{12}(?:-[A-Za-z0-9]+)?)','<GUID已隐藏>',_s )
                # 日志页会显示在界面上，出口地址等网络信息一律留在本机文件里。
                _s =_re_log .sub (r'\b(?:\d{1,3}\.){3}\d{1,3}\b','<地址已隐藏>',_s )
                _s =_re_log .sub (r'\b(?:[0-9A-Fa-f]{1,4}:){3,}[0-9A-Fa-f:]+\b','<地址已隐藏>',_s )
                _s =_re_log .sub (r'(?i)\bUID:[0-9a-f]{16,64}\b','UID:<已隐藏>',_s )
                clean_lines .append (_s )
            log_data ={
            "count":len (global_log_ring ),
            "uptime_sec":int (time .time ()-server_start_time ),
            "engine_ready":bool (resolver_ready ()),
            "lines":clean_lines ,
            }
            self ._send (200 ,json .dumps (log_data ,ensure_ascii =False ),'application/json; charset=utf-8',head_only =head_only )
            return 
        if path =='/all.m3u':
            host =self .headers .get ('Host',f'localhost:{server_port }')
            proto =self .headers .get ('X-Forwarded-Proto','http').split (',')[0 ].strip ().lower ()or 'http'
            qs =urllib .parse .parse_qs (parts .query )
            target_group =qs .get ('group',[None ])[0 ]
            k4_val =qs .get ('k4',['0'])[0 ].lower ()
            only_4k =k4_val in ('1','true','yes')
            lines =[
            '#EXTM3U url-tvg="https://epg.136605.xyz/3days.xml.gz,https://epg.zsdc.eu.org/t.xml.gz" x-tvg-url="https://epg.136605.xyz/3days.xml.gz"',
            '#EXT-X-APTV-PREVIEW: FALSE',
            '#EXT-X-APTV-LATENCY: FALSE',
            '#EXT-X-APTV-LOGO: FALSE'
            ]
            for ch_meta in global_channel_dir .unique_channels ():
                slug =ch_meta ['slug']
                name =ch_meta ['name']
                grp =ch_meta ['group']
                logo =ch_meta ['logo']
                tid =ch_meta ['tvg_id']
                if target_group and target_group not in grp :
                    continue 
                if only_4k and (slug not in TRUE_4K_CHANNELS ):
                    continue 
                attrs =f' tvg-id="{tid }" tvg-name="{name }" tvg-logo="{logo }" group-title="{grp }"'
                if slug in TIMESHIFT_SUPPORTED :
                    attrs +=' catchup="append" catchup-days="7" catchup-source="?playseek=${(b)yyyyMMddHHmmss}-${(e)yyyyMMddHHmmss}"'
                lines .append (f'#EXTINF:-1{attrs },{name }')
                lines .append (f'{proto }://{host }/{slug }.m3u8')
            self ._send (200 ,'\n'.join (lines )+'\n','application/vnd.apple.mpegurl',head_only =head_only )
            return 
        if path =='/diag':
            info =[]
            now =time .time ()
            info .append ("====================================================")
            info .append (f"ysp-live {__version__} 诊断报告 (运行时间: {int (now -server_start_time )}s)")
            info .append ("📢 首发地址")
            info .append (f"社区：Gary's Club ({AUTHOR_COMMUNITY})")
            info .append (f"频道：Gary's Club Channel ({AUTHOR_CHANNEL})")
            info .append ("⚠️ 其他任何分发渠道均非作者本人！")
            info .append ("====================================================")
            engine_status ='就绪'if resolver_ready ()else '未就绪(1080p自动回退)'
            s0 =resolver .state .sessions .get (0 )if resolver else None 
            if s0 and resolver :
                resolver .evict_idle_links (s0 ,LINK_IDLE_TIMEOUT )
            links_limit_cfg =getattr (resolver .args ,'links_per_device',6 )if resolver else 6 
            pool_ch_count =len (active_backend_channels )
            info .append (f"单设备并发池状态: {engine_status }")
            info .append (f"高码率设备状态 ({pool_ch_count } 路共用): {('有效'if s0 and resolver and resolver .app_session_fresh (s0 )else '未就绪')}, 占用={len (s0 .linked_channels )if s0 else 0 }/{links_limit_cfg }, 心跳={(s0 .heartbeat_count if s0 else 0 )}, GUID={(s0 .cloud_guid if s0 else '无')}")
            if s0 and s0 .last_heartbeat_error :
                info .append (f'Slot 0 心跳日志: {s0 .last_heartbeat_error }')
            c_stats =global_ts_cache .stats ()
            j_stats =global_jce_gate .stats ()
            j_cached =sum (1 for c in CHANNEL_MAP .values ()if c .jce_m3u8_url and now <c .jce_url_hard_expire )
            info .append (f"JCE 1080p 通道: 协议=iOS-50001, 活跃窗口缓存={j_cached }路, 排队={j_stats ['waiting']}, 冷却剩余={j_stats ['cooldown_rem_ms']}ms")
            info .append (f"分片内存缓存: 条目={c_stats ['count']}, 占用={c_stats ['size_mb']}MB, 命中率={c_stats ['hit_rate']} (命中:{c_stats ['hits']}/未中:{c_stats ['misses']})")
            info .append ('--- 频道状态列表 ---')
            for ch_meta in global_channel_dir .unique_channels ():
                slug =ch_meta ['slug']
                ch =CHANNEL_MAP .get (slug )
                age ='%ds前'%int (now -ch .last_ok )if ch and ch .last_ok else '从未拉取'
                source = ch.timeline.source if ch and slug in active_backend_channels else None
                mode_str = '4K/高码率' if source == 'device' else (source or (ch.mode if ch and ch.last_ok else 'idle'))
                cooldown_str =''
                if resolver and resolver .is_channel_in_cooldown (slug ):
                    fail_info =resolver .get_channel_failure_info (slug )
                    if fail_info :
                        cd =15.0 if fail_info [2 ]<=1 else (60.0 if fail_info [2 ]==2 else 120.0 )
                        rem_sec =max (0 ,int (cd -(now -fail_info [0 ])))
                        cooldown_str =f' [高码冷却剩{rem_sec }s]'
                err_msg =ch .last_error if ch else '无'
                info .append (f"{slug } ({ch_meta ['name']}) 模式={mode_str }{cooldown_str } 上次刷新={age } 错误={err_msg or '无'}")
            if global_log_ring :
                info .append ('--- 最近运行事件 (最新 30 条) ---')
                clean_logs = [re.sub(r'\033\[[0-9;]*m', '', line) for line in list(global_log_ring)[-30:]]
                info .extend (clean_logs)
            self ._send (200 ,'\n'.join (info )+'\n',head_only =head_only )
            return 
        if path =='/debug_ip':
            # 诊断用：确认设备访问上游时的真实出口地址（IPv4 / IPv6 会完全改变
            # CDN 的节点分配与签名校验结果）
            out ={}
            for tag ,fn in (('okhttp',lambda :_java_fetch_text ('https://ifconfig.me/ip',{'User-Agent':'curl/8.7'},8.0 )[0]),):
                try :
                    out [tag ]=(fn ()or '').strip ()
                except Exception as e :
                    out [tag ]='err:%s'%str (e )[:60 ]
            try :
                req =urllib .request .Request ('https://ifconfig.me/ip',headers ={'User-Agent':'curl/8.7'})
                with urllib .request .urlopen (req ,timeout =8 )as r :
                    out ['python']=r .read ().decode ().strip ()
            except Exception as e :
                out ['python']='err:%s'%str (e )[:60 ]
            try :
                out ['hosts']=sorted ({ai [4 ][0 ]for ai in socket .getaddrinfo ('live-dtocnc-cdn.ysp.cctv.cn',443 ,proto =socket .IPPROTO_TCP )})
            except Exception as e :
                out ['hosts']='err:%s'%str (e )[:60 ]
            self ._send (200 ,json .dumps (out ,ensure_ascii =False )+'\n','application/json',head_only =head_only )
            return 
        if path =='/debug_url':
            # 诊断用：只取址不请求，便于在另一台设备（同一出口）验证地址本身是否有效。
            qs =urllib .parse .parse_qs (parts .query )
            slug =normalize_channel (qs .get ('ch',['jsws'])[0 ]or 'jsws')
            via =qs .get ('via',[None ])[0 ]
            defn =qs .get ('defn',[''])[0 ]
            ch =CHANNEL_MAP .get (ALIAS_MAP .get (slug ,slug ))
            if not ch :
                self ._send (404 ,'unknown channel\n',head_only =head_only )
                return 
            try :
                urls ,hdrs =bk_playurls (ch .sid ,ch .pid ,defn or ch .defn ,via =via )
                payload ={'channel':slug ,'via':via or BK_SIGN_VIA ,'ts':time .time (),'urls':urls ,'auth_header_keys':sorted (hdrs .keys ()),'bkinfo_url':_bk_diag_get ('url','')or '' ,'info':_bk_diag_get ('info',{}),'keys':_bk_diag_get ('keys',[]),'small':_bk_diag_get ('small',{})}
            except Exception as e :
                payload ={'channel':slug ,'ts':time .time (),'error':str (e )[:200 ]}
            self ._send (200 ,json .dumps (payload ,ensure_ascii =False )+'\n','application/json',head_only =head_only )
            return 
        if path =='/jce':
            # 诊断用：强制走设备协议（JCE）解析一次，验证非设备频道能否也用高码率主路。
            qs =urllib .parse .parse_qs (parts .query )
            slug =normalize_channel (qs .get ('ch',['jsws'])[0 ]or 'jsws')
            ch =CHANNEL_MAP .get (ALIAS_MAP .get (slug ,slug ))
            if not ch :
                self ._send (404 ,'unknown channel\n',head_only =head_only )
                return 
            t0 =time .time ()
            try :
                ok =jce_refresh (ch ,is_foreground =True )
                err =''
            except Exception as e :
                ok =False 
                err =('%s: %s'%(type (e ).__name__ ,e ))[:160 ]
            pl =ch .jce_m3u8_url or ''
            try :
                text ,_fu =_http_fetch_text (pl ,{'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'},8.0 )if pl else ('',None )
                head =(text or '')[:120 ].replace ('\n','|')
            except Exception as e :
                head ='fetch err %s'%str (e )[:60 ]
            payload ={'channel':slug ,'ok':bool (ok ),'error':err ,'elapsed_ms':int ((time .time ()-t0 )*1000 ),
                      'in_device_pool':slug in active_backend_channels ,'mode':ch .mode ,'url_host':url_host (pl ),'head':head }
            self ._send (200 ,json .dumps (payload ,ensure_ascii =False )+'\n','application/json',head_only =head_only )
            return 
        if path =='/probe':
            # 诊断用：对同一频道「当场取址 + 立即拉取」，四种组合（取址栈 × 拉取栈）
            # 全在设备内部一次完成，避免 URL 10 秒有效期与跨设备干扰带来的误判。
            qs =urllib .parse .parse_qs (parts .query )
            slug =normalize_channel (qs .get ('ch',['jsws'])[0 ]or 'jsws')
            ch =CHANNEL_MAP .get (ALIAS_MAP .get (slug ,slug ))
            if not ch :
                self ._send (404 ,'unknown channel\n',head_only =head_only )
                return 
            reps =[]
            want =qs .get ('sign',[''])[0 ]
            fam =qs .get ('fam',[''])[0 ]
            for sign_via in ([want ]if want in ('py','java')else ['py','java']):
                reps .append (_probe_round (ch .sid ,ch .pid ,ch .defn ,sign_via ,fam ))
            self ._send (200 ,json .dumps (reps ,ensure_ascii =False )+'\n','application/json',head_only =head_only )
            return 
        if path =='/echo_fetch':
            # 诊断用：拿设备自身去请求指定地址，返回状态码/耗时/入口 IP/正文首段。
            # 用来分清「地址无效」与「这条 TLS 栈的请求被拒」——两者都表现为 403，
            # 但只有把「取址栈」和「拉取栈」分离测试才能定案。
            qs =urllib .parse .parse_qs (parts .query )
            target =qs .get ('u',[''])[0 ]
            if not target :
                self ._send (400 ,'missing u\n',head_only =head_only )
                return 
            via =qs .get ('via',['py'])[0 ].lower ()
            fam =qs .get ('fam',[''])[0 ]
            hdrs ={'User-Agent':'qqlive','Referer':'https://live.cctv.cn/','Accept':'*/*'}
            info ={'url':target [:120 ],'via':via }
            t0 =time .time ()
            if via =='java':
                try :
                    st ,_ct ,txt ,furl =_java_fetch_raw (target ,hdrs ,8.0 ,fam )
                    info ['status']=st 
                    info ['body']=(txt or '')[:4000 ]
                except Exception as e :
                    info ['error']=str (e )[:120 ]
            else :
                try :
                    req =urllib .request .Request (target ,headers =hdrs )
                    with urllib .request .urlopen (req ,timeout =8 )as r :
                        info ['status']=r .status 
                        info ['body']=r .read ()[:4000 ].decode ('utf-8','replace')
                except urllib .error .HTTPError as he :
                    info ['status']=he .code 
                    try :
                        raw =he .read ()[:400 ]
                        m =re .search (rb'<title>(.*?)</title>',raw ,re .S |re .I )
                        info ['body']=(m .group (1 ).decode ('gbk','replace')if m else raw [:120 ].decode ('utf-8','replace'))
                    except Exception :
                        pass 
                except Exception as e :
                    info ['error']=str (e )[:120 ]
            info ['elapsed_ms']=int ((time .time ()-t0 )*1000 )
            self ._send (200 ,json .dumps (info ,ensure_ascii =False )+'\n','application/json',head_only =head_only )
            return 
        if path in ('/proxy.ts','/proxy'):
            token =proxy_ts_token (self .path )
            if not token :
                self ._send (400 ,'missing proxy ts token\n',head_only =head_only )
                return 
            try :
                real_url =decode_proxy_ts_url (token )
            except YsptpError as err :
                self ._send (400 ,f'{err }\n',head_only =head_only )
                return 
            # 回看分片前瞻预取：播放器取第 N 片时，后台提前拉好 N+1~N+4。
            # 仅对序号型时移分片生效，且预取请求自身（带标记）不再递归触发。
            if self .headers .get (_CU_PREFETCH_MARK )!='1'and 'timeshift='in real_url :
                _cu_spawn_prefetch (real_url ,server_port )
            range_header =self .headers .get ('Range')
            # 分片稳定键：签名 URL 每轮刷新都变，但同一分片内容不变。
            # 缓存与在途合并都按稳定键走，跨签名的同内容请求才能命中。
            _seg_ck =_seg_stable_key (real_url )
            # Range: bytes=0- 是播放器取分片的标准形式，等价于「要完整分片」。
            # 旧逻辑只要有 Range 就绕过缓存，导致 RAM 缓存对播放器完全无效：
            # 每片都现拉上游 2.6~3.5s，片长只有 4s 的频道播放器永远追不上，
            # 表现为画面永久静止（真机链路上游截断更严重时尤为明显）。
            # 起点为 0 的开区间 Range 视同完整请求，允许命中缓存（以 200 完整体回）。
            _range_from_zero =False 
            if range_header :
                _range_from_zero =bool (re .match (r'bytes\s*=\s*0-\s*$',range_header .strip (),re .IGNORECASE ))
            cached_item =global_ts_cache .get (_seg_ck )if (not range_header or _range_from_zero )else None 
            if cached_item is not None :
                cached_bytes ,cached_headers =cached_item 
                try :
                    self .send_response (200 )
                    for k ,v in cached_headers .items ():
                        self .send_header (k ,v )
                    self .send_header ('X-Cache','HIT-RAM')
                    self .send_header ('Access-Control-Allow-Origin','*')
                    self .send_header ('Cache-Control','public, max-age=300')
                    self .end_headers ()
                    if not head_only :
                        self .wfile .write (cached_bytes )
                    return 
                except (BrokenPipeError ,ConnectionResetError ):
                    return 
            # 同 URL 请求合并：已有在途拉取时，后来者等待其完成并直接读缓存，
            # 避免对上游并发请求同一分片 URL（并发第二路会被 CDN 整体 403）。
            _ts_owner =False 
            with _TS_INFLIGHT_LOCK :
                _ts_ev =_TS_INFLIGHT .get (_seg_ck )
                if _ts_ev is None :
                    _ts_ev =threading .Event ()
                    _TS_INFLIGHT [_seg_ck ]=_ts_ev 
                    _ts_owner =True 
            if not _ts_owner :
                _waited =_ts_ev .wait (timeout =12.0 )
                _sf_item =global_ts_cache .get (_seg_ck )if _waited else None 
                if _sf_item is not None :
                    _sf_bytes ,_sf_headers =_sf_item 
                    try :
                        self .send_response (200 )
                        for k ,v in _sf_headers .items ():
                            self .send_header (k ,v )
                        self .send_header ('X-Cache','HIT-RAM-WAIT')
                        self .send_header ('Access-Control-Allow-Origin','*')
                        self .send_header ('Cache-Control','public, max-age=300')
                        self .end_headers ()
                        if not head_only :
                            self .wfile .write (_sf_bytes )
                    except (BrokenPipeError ,ConnectionResetError ):
                        pass 
                    return 
                if _waited :
                    # 对方完成了但没入缓存（其拉取失败）：尝试接手再拉一次
                    with _TS_INFLIGHT_LOCK :
                        if _seg_ck not in _TS_INFLIGHT :
                            _TS_INFLIGHT [_seg_ck ]=threading .Event ()
                            _ts_owner =True 
                if not _ts_owner :
                    # 对方仍在拉（等待超时）：宁可让播放器立即重试，也不触发上游 403
                    try :
                        self .send_error (502 ,'ts inflight conflict')
                    except Exception :
                        pass 
                    return 
            try :
                playback_headers =resolver .playback_headers_for_ts_url (real_url )if resolver else {}
            except YsptpError as err :
                self ._send (500 ,f'{err }\n',head_only =head_only )
                return 
            # 分片转发：优先按 CDN 下发的原地址请求。
            # 注意：ysp CDN 的部分边缘节点会把 Python/OpenSSL 的 TLS 指纹判为脚本客户端，
            # 对 https 分片直接回 403（页面文案 "Invalid Request"）；同一地址改走 http、
            # 或改走系统 OkHttp 都能正常取到分片。因此 https 收到 401/403/451 时自动降级到
            # http 重试，并把该 host 记下来，后续分片直接走 http（省掉一次无效往返）。
            try :
                parts_url =urllib .parse .urlsplit (real_url )
                host =parts_url .hostname 
                if not host :
                    self ._send (400 ,'invalid ts host\n',head_only =head_only )
                    return 
                extra ={}
                # 上游 CDN 对不带 Range 的请求会随机掐断响应（声明 2~3MB 实发几百 KB），
                # 带 Range: bytes=0- 的请求实测不被截断。播放器取整片时通常不带 Range，
                # 这里主动注入，把「截断→1MB 步长续传补全」的多次往返（每次 2~8s，
                # 周期性卡顿的主因）压缩成一次请求。注入后拿到的 206 若内容完整，
                # 交付时降级为 200（播放器本就没请求 Range）。
                _injected_range =False
                if range_header :
                    extra ['Range']=header_value_clean (range_header )
                elif _JCE_PRIMARY_CDN_RE .match (real_url ):
                    # tlivecloud 对无上限 bytes=0- 会随机掐断（声明 3MB 实发 1.5MB），
                    # 随后 1MB 步长慢速续传单片要 9~10s，播放器缓冲跟不上导致卡顿。
                    # 实测带明确上限的小 Range 请求不被截断：首次只取 1MB，靠下面的
                    # 续传循环按 total 补满，把单片压回秒级。仅限 tlivecloud，
                    # 高码率设备协议分片（mobilelive）与带 Range 的回看不受影响。
                    extra ['Range']='bytes=0-1048575'
                    _injected_range =True
                else :
                    extra ['Range']='bytes=0-'
                    _injected_range =True
                headers =_playback_request_headers (playback_headers ,extra )
                req_method ='HEAD'if head_only else 'GET'

                def _open_ts (u ,conn_timeout =30 ,fam =None ):
                    p =urllib .parse .urlsplit (u )
                    h =p .hostname 
                    https =p .scheme =='https'
                    pt =p .port or (443 if https else 80 )
                    tgt =p .path or '/'
                    if p .query :
                        tgt +='?'+p .query 
                    hd =dict (headers )
                    hd ['Host']=f'{h }:{p .port }'if p .port else h 
                    if https :
                        c =http .client .HTTPSConnection (h ,pt ,timeout =conn_timeout ,context =ssl .create_default_context ())
                    else :
                        c =http .client .HTTPConnection (h ,pt ,timeout =conn_timeout )
                    # 显式指定出口地址族：分片与取址必须走同一族，
                    # 且不同族在上游的放行策略确实不同（实测同地址 IPv4 200、IPv6 被拒）。
                    if fam :
                        try :
                            _infos =socket .getaddrinfo (h ,pt ,socket .AF_INET6 if fam =='6'else socket .AF_INET ,socket .SOCK_STREAM )
                            _ip =_infos [0 ][4 ][0 ]if _infos else None 
                        except OSError :
                            _ip =None 
                        if _ip :
                            _target =(_ip ,pt )
                            def _create_conn (address ,timeout =None ,source_address =None ):
                                return socket .create_connection (_target ,timeout or conn_timeout )
                            c ._create_connection =_create_conn 
                    try :
                        c .request (req_method ,tgt ,headers =hd )
                        return c ,c .getresponse ()
                    except Exception :
                        try :
                            c .close ()
                        except Exception :
                            pass 
                        raise 

                host_key =host .lower ()
                alt_url ='http://'+real_url [8 :]if real_url .startswith ('https://')else None 
                # 分片拉取要同时考虑协议（https/http）与出口族（v6/v4）两个维度：
                # 上游对不同协议、不同族的放行策略并不一致，且会随时间翻转
                # （踩过：https 被反爬拒而 http 可用；隔天 http 全 403、https 反而 200）。
                # 因此按「短期记忆优先 + 另一组合兜底」逐个尝试，每次失败都汇总进日志，
                # 避免再出现「静默 502、无任何线索」的情况。
                _remember_http =alt_url is not None and _TS_HTTPS_BLOCKED .get (host_key ,0 )>time .time ()
                # 候选 = 主 host 各协议 + tlivecloud 主 host 失败后的 bk 变体 host。
                # 变体 host（bktlivecloud-playback-cdn）与列表层的
                # _jce_playback_candidates 同源：实测主 host 间歇性全组合 403 时，
                # 变体 host 常常可用（机顶盒/模拟器都验证过），是直播卡死的关键兜底。
                _seg_cands =[]
                if _remember_http :
                    _seg_cands +=[('http',alt_url ),('https',real_url )]
                elif alt_url is not None :
                    _seg_cands +=[('https',real_url ),('http',alt_url )]
                else :
                    _seg_cands +=[('https',real_url )]
                if _JCE_PRIMARY_CDN_RE .match (real_url ):
                    _bk_url =_JCE_PRIMARY_CDN_RE .sub (r'\1bktlivecloud-playback-cdn\2',real_url ,count =1 )
                    _bk_alt ='http://'+_bk_url [8 :]if _bk_url .startswith ('https://')else None 
                    if _remember_http :
                        _seg_cands +=[('bk-http',_bk_alt ),('bk-https',_bk_url )]
                    else :
                        _seg_cands +=[('bk-https',_bk_url ),('bk-http',_bk_alt )]
                # 地址族按记忆优先：上次某族成功、默认族被拒的 host，直接先试成功族
                _pref_e =_TS_FAM_PREF .get (host_key )
                if _pref_e is not None and _pref_e [1 ]<=time .time () :
                    _TS_FAM_PREF .pop (host_key ,None )
                    _pref_e =None 
                _fam_order =list (_bk_family_order ())
                if _pref_e is not None and _pref_e [0 ]in _fam_order :
                    _fam_order =[_pref_e [0 ]]+[f for f in _fam_order if f !=_pref_e [0 ]]
                _seg_errs =[]
                _seg_hit =''
                _seg_deadline =time .time ()+9.0   # 分片总预算：宁可尽快失败让播放器重试，也不要挂满 30s
                conn ,resp =None ,None 
                _prefetched =b''   # 选定响应时预读的首块，避免空体被当成成功转发
                for _scheme ,_u in _seg_cands :
                    for _fam in _fam_order :
                        _left =_seg_deadline -time .time ()
                        if _left <1.0 :
                            _seg_errs .append ('budget-exhausted')
                            break 
                        _c =_r =None 
                        try :
                            _c ,_r =_open_ts (_u ,min (6 if _scheme =='https'and alt_url else 30 ,_left ),_fam )
                        except Exception as _e :
                            _seg_errs .append (f'{_scheme}/v{_fam}:{type (_e ).__name__}({str (_e )[:50 ]})')
                            continue 
                        # 播放器（HLS/Media3）取分片会带 Range 头，上游返回 206 Partial Content。
                        # 旧判定只认 200，把合法的 206 全判失败（日志四种组合全是 206 却报
                        # upstream ts unavailable -> 502 -> 播放器报 2004）。206 与 200 同为
                        # 有效响应，下游已按 resp.status 原样回送并透传 Content-Range，这里放行；
                        # 完整内容缓存仍只收 200（206 是部分内容，不入缓存）。
                        if _r is not None and _r .status in (200 ,206 ):
                            # 上游有时会回「200/206 + 完整 Content-Length」但 body 为 0 字节
                            # （时移 CDN 故障时的典型表现）。若照常转发，播放器按 Content-Length
                            # 等待却读不到数据，直接报 ERROR_CODE_IO_NETWORK_CONNECTION_FAILED(2001)。
                            # 这里先预读一块验证确有数据；空体视为该组合失败，换协议/地址族重试。
                            try :
                                _first =_r .read (262144 )
                            except Exception :
                                _first =b''
                            if not _first :
                                _seg_errs .append (f'{_scheme}/v{_fam}:empty-body')
                                try :
                                    _c .close ()
                                except Exception :
                                    pass 
                                continue 
                            conn ,resp ,_prefetched =_c ,_r ,_first 
                            _seg_hit =f'{_scheme}/v{_fam}'
                            # 成功族写记忆 / 默认族畅通则撤销记忆（见 _TS_FAM_PREF 注释）
                            if _fam !=_bk_family_order ()[0 ] :
                                _TS_FAM_PREF [host_key ]=(_fam ,time .time ()+_TS_FAM_TTL )
                            elif _TS_FAM_PREF .pop (host_key ,None ) is not None :
                                pass 
                            if _scheme =='http'and alt_url :
                                _TS_HTTPS_BLOCKED [host_key ]=time .time ()+_TS_HTTPS_TTL 
                                _ts_blocked_persist ()
                                log (f'[网络] {host } 的 https 分片不可用，改用 http 拉取',min_interval =300.0 )
                            elif _TS_HTTPS_BLOCKED .pop (host_key ,None )is not None :
                                # https 恢复可用：撤销 http 记忆，后续直接走 https。
                                _ts_blocked_persist ()
                            break 
                        _seg_errs .append (f'{_scheme}/v{_fam}:{_r .status if _r is not None else "noresp"}')
                        try :
                            if _c is not None :
                                _c .close ()
                        except Exception :
                            pass 
                    if conn is not None :
                        break 
                if conn is None :
                    # 分片失败以前只变成 502 -> 播放器 2004，网关侧没有任何记录，
                    # 无法区分空体、403、连接重置还是预算耗尽。这里把每种组合的
                    # 结果写进本地日志（不含签名 token）。
                    log (f'[分片] {host } 所有组合失败: '+' | '.join (_seg_errs [:6 ]),min_interval =2.0 )
                    # tlivecloud 直播分片 403 → 记入死亡窗口（bk_refresh 与
                    # jce_refresh 依此跳过该路由，见 _TLIVECLOUD_TS_DEAD_UNTIL 注释）
                    if _JCE_PRIMARY_CDN_RE .match (real_url ):
                        global _TLIVECLOUD_TS_DEAD_UNTIL 
                        if _TLIVECLOUD_TS_DEAD_UNTIL <time .time () :
                            _TLIVECLOUD_TS_DEAD_UNTIL =time .time ()+_TLIVECLOUD_TS_DEAD_TTL 
                            log ('[分片] tlivecloud 直播分片被上游 403，600s 内相关频道自动转时移路由',min_interval =30.0 )
                    raise RuntimeError ('upstream ts unavailable | '+' | '.join (_seg_errs [:6 ]))
                # 记录分片转发耗时：首屏黑屏十几秒时，这里能分清是上游慢
                # 还是播放器根本没来取分片（后者日志里不会有任何分片记录）。
                _seg_t0 =time .time ()
                try :
                    resp_headers ={}
                    for k ,v in resp .getheaders ():
                        kl =k .lower ()
                        if kl in ('content-type','content-range','accept-ranges','content-length','location'):
                            resp_headers [kl ]=v 
                    # 上游（尤其时移 CDN）会声明 3MB 的 Content-Length，却只发
                    # 几百 KB 就提前断流。原样透传时播放器按声明长度等待剩余数据，
                    # 读不到就报 2001（IO 连接失败）。这里先把分片读完，再按真实
                    # 字节数重写 Content-Length / Content-Range，让响应自洽。
                    body =bytearray (_prefetched )
                    if not head_only :
                        while True :
                            chunk =resp .read (262144 )
                            if not chunk :
                                break 
                            if len (body )+len (chunk )>35 *1024 *1024 :
                                break 
                            body .extend (chunk )
                    actual =len (body )
                    declared =None 
                    # 分段首片是 206，Content-Length 只有本段长度(1MB)，真实总长在
                    # Content-Range 的 /total 里。必须优先读 total，否则会把 1MB 段
                    # 当成完整分片直接交付，播放器拿到残缺 TS 会卡死。
                    _m_total =re .search (r'/(\d+)\s*$',resp_headers .get ('content-range',''))
                    if _m_total :
                        try :
                            declared =int (_m_total .group (1 ))
                        except ValueError :
                            pass 
                    if declared is None :
                        try :
                            declared =int (resp_headers ['content-length'])if 'content-length'in resp_headers else None 
                        except ValueError :
                            pass 
                    status =resp .status 
                    truncated =bool (declared and actual and declared >actual *1.05 )
                    # 续传按「从头累计」的字节偏移进行，只处理起点为 0 的响应；
                    # 播放器随机中段 Range 的场景保持旧的长度重写行为。
                    _cr_start =0 
                    _m_cr =re .match (r'bytes\s+(\d+)-',resp_headers .get ('content-range',''))
                    if _m_cr :
                        _cr_start =int (_m_cr .group (1 ))
                    if _cr_start :
                        truncated =False 
                    # 上游 CDN 会随机把响应掐断（声明2.2MB 实发1.4KB~几百KB）。
                    # 直接交付残缺 TS 时，播放器只能播到半帧就跳下一片，画面表现为
                    # 「内容交错乱跳」，遇到 1KB 级碎片直接卡死。上游支持 Range 续传
                    # （官方新版同款解法），这里按 1MB 步长把剩余字节补全，补全失败
                    # 再退回「按实际字节数重写长度」的旧行为。
                    if truncated and not head_only :
                        _comp_dl =time .time ()+10.0 
                        _comp_scheme ,_comp_fam =(_seg_hit .split ('/')+[None ])[:2 ]
                        if _comp_fam and _comp_fam .startswith ('v'):
                            _comp_fam =_comp_fam [1 :]
                        for _step in range (24 ):
                            _left =_comp_dl -time .time ()
                            if _left <0.5 or actual >=declared :
                                break 
                            _end =min (declared -1 ,actual +1048576 -1 )
                            _rc =_rr =None 
                            try :
                                _comp_hdrs =dict (headers )
                                _comp_hdrs ['Range']=f'bytes={actual }-{_end }'
                                _save_h =headers 
                                headers =_comp_hdrs 
                                try :
                                    _rc ,_rr =_open_ts (real_url if _comp_scheme !='http'else alt_url ,min (4.0 ,_left ),_comp_fam if _comp_fam not in (None ,'None')else None )
                                finally :
                                    headers =_save_h 
                                if _rr is None or _rr .status !=206 :
                                    if _rc is not None :
                                        _rc .close ()
                                    break 
                                while True :
                                    _ck =_rr .read (262144 )
                                    if not _ck or len (body )>=declared :
                                        break 
                                    body .extend (_ck )
                                actual =len (body )
                            except Exception :
                                pass 
                            finally :
                                if _rc is not None :
                                    try :
                                        _rc .close ()
                                    except Exception :
                                        pass 
                        if actual >=declared :
                            truncated =False 
                            status =200 
                            log (f'[分片] {host } 断流分片已续传补全: {declared }B',min_interval =10.0 )
                        else :
                            log (f'[分片] {host } 上游断流续传不足: 声明{declared }B 实际{actual }B 状态={resp .status }',min_interval =5.0 )
                    elif truncated :
                        log (f'[分片] {host } 上游断流已修正: 声明{declared }B 实际{actual }B 状态={resp .status }',min_interval =5.0 )
                    if truncated and status ==206 :
                        # 续传不足仍要交付残缺分片时，把 206 降为 200，
                        # 播放器按完整分片处理，读到 EOF 就继续下一片。
                        status =200
                    elif _injected_range and status ==206 and not truncated :
                        # 主动注入的 bytes=0- 拿到了完整内容：按无 Range 请求的语义
                        # 交付 200（不带 Content-Range），播放器按完整分片处理
                        status =200
                    out_headers ={}
                    for _src ,_dst in (('content-type','Content-Type'),('accept-ranges','Accept-Ranges'),('location','Location')):
                        if _src in resp_headers :
                            out_headers [_dst ]=resp_headers [_src ]
                    if status ==206 :
                        _m =re .match (r'bytes\s+(\d+)-(\d+)/(\d+|\*)',resp_headers .get ('content-range',''))
                        _start =int (_m .group (1 ))if _m else 0 
                        _total =_m .group (3 )if _m else '*'
                        out_headers ['Content-Range']=f'bytes {_start }-{_start +actual -1 }/{_total }'
                    out_headers ['Content-Length']=str (actual )
                    self .send_response (status )
                    for k ,v in out_headers .items ():
                        self .send_header (k ,v )
                    self .send_header ('X-Cache','MISS-UPSTREAM')
                    self .send_header ('Access-Control-Allow-Origin','*')
                    self .send_header ('Cache-Control','public, max-age=300')
                    self .end_headers ()
                    if not head_only and body :
                        self .wfile .write (bytes (body ))
                        # 缓存写入：不再局限于 200。请求起点为 0（无 Range 或 bytes=0-）
                        # 且收满声明字节数时，即使上游以 206 回（带 bytes=0- 的上游
                        # 响应内容就是完整分片，且带 Range 的请求不会被 CDN 随机截断），
                        # 也按完整分片入缓存，供后续请求（含预取回填）命中。
                        if status in (200 ,206 )and (declared is None or actual ==declared )and (_range_from_zero or not range_header ):
                            global_ts_cache .set (_seg_ck ,bytes (body ),out_headers )
                    if _seg_errs :
                        log (f'[分片] {host } 切换 {_seg_hit } 成功（前置失败: '+' | '.join (_seg_errs [:4 ])+'）',min_interval =5.0 )
                finally :
                    conn .close ()
                    _seg_cost =time .time ()-_seg_t0 
                    if _seg_cost >2.5 :
                        log (f'[网络] 分片转发耗时 {_seg_cost :.1f}s（状态 {resp .status }，{host }）',min_interval =20.0 )
            except (BrokenPipeError ,ConnectionResetError ):
                pass 
            except Exception as e :
                # 分片失败以前是静默的 502：播放器只表现为黑屏，日志里查不到任何线索。
                # 这里必须留一行，写明 host 与各组合的失败原因。
                try :
                    log (f'[网络] 分片拉取失败 {locals ().get ("host","?")} | {str (e )[:220 ]}',min_interval =5.0 )
                except Exception :
                    pass 
                try :
                    self .send_error (502 ,f'Upstream CDN error: {e }')
                except Exception :
                    pass 
            finally :
                # 拉取结束（无论成败）都要唤醒同 URL 的等待者并清掉在途登记
                if _ts_owner :
                    with _TS_INFLIGHT_LOCK :
                        _ev_done =_TS_INFLIGHT .pop (_seg_ck ,None )
                    if _ev_done is not None :
                        _ev_done .set ()
            return 
        if path =='/engine_proxy':
            qs =urllib .parse .parse_qs (parts .query )
            target =qs .get ('url',[''])[0 ]
            if not target :
                self ._send (400 ,'missing url\n',head_only =head_only )
                return 
            if not _is_safe_engine_proxy_url (target ):
                self ._send (403 ,'forbidden url\n',head_only =head_only )
                return 
            try :
                req =urllib .request .Request (target ,headers ={'User-Agent':UA ,'Accept':'*/*'})
                with urllib .request .urlopen (req ,timeout =10.0 )as resp :
                    data =resp .read (35 *1024 *1024 +1 )
                    if len (data )>35 *1024 *1024 :
                        self ._send (502 ,'upstream segment too large\n',head_only =head_only )
                        return 
                    self ._send (resp .status ,data ,resp .headers .get ('Content-Type','video/mp2t'),head_only =head_only )
            except Exception as e :
                self ._send (502 ,f'engine proxy error: {e }\n',head_only =head_only )
            return 
        m =re .match (r'^/([\w-]+)\.m3u8$',path )
        if m :
            self.live_request_started = time.monotonic_ns()
            raw_slug =normalize_channel (m .group (1 ))
            canonical =ALIAS_MAP .get (raw_slug ,raw_slug )
            ch =get_channel_instance (canonical )
            if not ch :
                self ._send (404 ,'未知频道\n',head_only =head_only )
                return 
            # 记录每次播放列表请求（同频道 30s 一条）：出问题时可确认
            # 「应用到底有没有把请求发出来」，分清是应用侧还是上游侧。
            log (f'[{canonical }] 收到播放列表请求',min_interval =30.0 )
            # 任何路径（含设备协议高码率直出）返回前都要更新活跃时间，
            # 否则后台刷新循环会在播放中误判「已空闲」而退出，之后只能靠切台重启。
            now_ts =time .time ()
            ch .last_access =now_ts 
            proto =self .headers .get ('X-Forwarded-Proto','http').split (',')[0 ].strip ().lower ()or 'http'
            if catchup_times and (canonical in TIMESHIFT_SUPPORTED ):
                start_ts ,end_ts =catchup_times 
                try :
                    pl =fetch_bk_catchup_playlist (ch ,start_ts ,end_ts )
                    if '#EXTINF:'in pl :
                        self ._send (200 ,pl ,'application/vnd.apple.mpegurl',head_only =head_only )
                        return 
                    log (f'[{canonical }] BK 回看返回空列表，回退直播',min_interval =10.0 )
                except Exception as e :
                    log (f'[{canonical }] BK 时移获取失败: {e }，回退直播',min_interval =10.0 )
            if canonical in active_backend_channels and resolver_ready ()and (resolver is not None ):
                # 高码率刚在播放中失败过就别再升档：反复 device<->bk 切换会往
                # 播放列表插入不连续点、重置序号，播放器表现为快进一下再卡住。
                if resolver .is_upgrade_blocked (canonical ):
                    log (f'[{canonical }] 高码率升档退避中，保持 1080p',min_interval =30.0 )
                elif not resolver .is_channel_in_cooldown (canonical ):
                    try :
                        host =self .headers .get ('Host',f'localhost:{server_port }')
                        pl =resolver .fetch_channel_playlist (canonical ,host ,proto )
                        if pl and '#EXTM3U'in pl and ('#EXTINF:' in pl or '#EXT-X-STREAM-INF:' in pl):
                            self.send_live_playlist(ch, 'device', pl, head_only)
                            return 
                    except Exception as e :
                        with resolver .state_lock :
                            resolver .state .cache .pop (canonical ,None )
                            resolver .state .playlist_cache .pop (canonical ,None )
                            prev =resolver .state .channel_failures .get (canonical )
                            fail_cnt =(prev [2 ]+1 )if prev else 1 
                            resolver .state .channel_failures [canonical ]=(now_f64 (),str (e ),fail_cnt )
                        fail_info =resolver .get_channel_failure_info (canonical )if resolver else None 
                        fail_cnt =fail_info [2 ]if fail_info else 1 
                        if fail_cnt <=1 :
                            cd_sec =15 
                        elif fail_cnt ==2 :
                            cd_sec =60 
                        else :
                            cd_sec =120 
                        clean_err =str (e ).strip ()
                        resolver .note_upgrade_failure (canonical )
                        log (f'[{canonical }] 高码率播放暂时受限 ({clean_err })，平滑回退 1080p (冷却 {cd_sec }s)',min_interval =5.0 )
            with ch .lock :
                cached_pl =ch .last_built_playlist 
                cached_source = ch.last_built_source
                cached_age =now_ts -ch .last_built_time 
            # 直播窗口只有 3~5 片（9~25s）：60s 缓存会让播放器拿到已经
            # 不再前进的窗口，表现为"播一会卡住，切台回来又好了"。
            # 缓存窗口收紧到 15s；之后再请求就强制走同步刷新。
            if cached_pl and cached_age <15.0 and ('#EXTM3U'in cached_pl ):
                self.send_live_playlist(ch, cached_source, cached_pl, head_only, cached=True)
                if cached_age >3.0 :
                    trigger_background_refresh (ch )
                return 
            # 陈旧播放列表兜底：只容许极短窗口（20s）。
            # 更旧的列表里分片大半已被 CDN 清理，喂给播放器只会“卡住—重播已缓存分片”
            # 无限循环（用户明确反馈：宁愿看不了也不要一直重复播放），故宁可直接报错。
            stale_pl =ch .last_built_playlist 
            stale_age =now_ts -ch .last_built_time 
            if stale_pl and '#EXTM3U'in stale_pl and stale_age <20.0 :
                log (f'[{ch .slug }] 换台暂用上次播放列表 (已用 {stale_age :.0f}s)，后台刷新中',min_interval =10.0 )
                trigger_background_refresh (ch )
                self .send_live_playlist(ch, ch .last_built_source, stale_pl, head_only, cached=True )
                return 
            # 上游刚失败过（典型：CDN 返回 403 风暴）就别让播放器干等：
            # 立即报错 + 后台再试一次。播放器收到 503 会自动重试，若后台这几秒内
            # 拿到了新数据，下一次重试就直接出画面——比让用户干等十几秒好得多。
            # 窗口取 60s：电视上的播放器重试间隔通常在数秒级，20s 窗口太短，
            # 用户重试时往往已经出界，于是又白白等满一次冷拉超时。
            if now_ts -getattr (ch ,'last_fail_time',0 )<60.0 and ('403'in (ch .last_error or '')or '503'in (ch .last_error or '')):
                log (f'[{ch .slug }] 60s 内已失败过，快速返回 503（{ch .last_error [:40 ]}）',min_interval =30.0 )
                trigger_background_refresh (ch )
                if '403'in (ch .last_error or ''):
                    self ._send (503 ,'频道 %s 的源暂时被上游拒绝（按频道下发，与网络无关），请稍后重试或换台\n'%ch .name ,head_only =head_only )
                else :
                    self ._send (503 ,'频道 %s 上游暂时拒绝 (%s)，请稍后重试或换台\n'%(ch .name ,ch .last_error [:60 ]),head_only =head_only )
                return 
            ch .register_client (self .connection )
            try :
                ensure_channel (ch )
            finally :
                ch .unregister_client (self .connection )
            pl =build_playlist (ch ,holdback =True )
            if pl and '#EXTM3U'in pl :
                with ch.lock:
                    source, pl = ch.last_built_source, ch.last_built_playlist
                self.send_live_playlist(ch, source, pl, head_only)
                return 
            if _is_socket_closed (self .connection ):
                return
            upstream_pl =fetch_upstream_engine_playlist (canonical ,self .headers .get ('Host',f'localhost:{server_port }'),proto )
            if upstream_pl and '#EXTM3U'in upstream_pl :
                self.send_live_playlist(ch, 'engine', upstream_pl, head_only)
                return 
            # 不再做“超过 20s 也硬塞旧列表”的兜底：那只会让播放器反复重播已缓存
            # 分片、卡住再重播（用户明确拒绝该体验）。直接报错，让用户换台或重试。
            # 记下失败时刻：播放器/用户的下一次重试走快速失败分支，
            # 不再每次都等满 6 秒（否则表现就是"黑屏好一会才报 2004"）。
            ch .last_fail_time =time .time ()
            if not ch .last_error :
                ch .last_error ='上游未返回可用播放列表'
            if '403'in (ch .last_error or ''):
                self ._send (503 ,'频道 %s 的源暂时被上游拒绝（按频道下发，与网络无关），请稍后重试或换台\n'%ch .name ,head_only =head_only )
            else :
                self ._send (503 ,'频道 %s 源暂时不可用 (%s)，请稍后重试或换台\n'%(ch .name ,ch .last_error or '拉取中'),head_only =head_only )
            return 
        self ._send (404 ,'not found\n',head_only =head_only )
def init_resolver ():
    if resolver is None :
        return 
    log ('[系统] 正在初始化设备协议并发池…')
    retry_count =0 
    while True :
        try :
            resolver .ensure_slot_session (0 )
            set_resolver_ready (True )
            log (f'[系统] 设备身份就绪，高码率并发池已激活 (全部 {len (active_backend_channels )} 路按需解析)')
            break 
        except Exception as e :
            retry_count +=1 
            log (f'[系统] 设备协议初始化第 {retry_count } 次重试中: {e }，4K/高码率频道暂走 1080p 回退',min_interval =10.0 )
            set_resolver_ready (False )
            if 'HTTP 400'in str (e ):
                resolver .rotate_device_on_400 ('init:'+str (e )[:60 ])
            backoff =min (15.0 * (1.5 ** min (retry_count - 1 ,4 )),60.0 )
            time .sleep (backoff )
companion_proc =None 
def is_port_listening (port :int ,host :str ='127.0.0.1')->bool :
    try :
        with socket .socket (socket .AF_INET ,socket .SOCK_STREAM )as s :
            s .settimeout (0.5 )
            return s .connect_ex ((host ,port ))==0 
    except Exception :
        return False 
def start_companion_engine (script_dir :str ,port :int =8787 ):
    global companion_proc 
    if is_port_listening (port ):
        log (f'[引擎] Web WASM 引擎已就绪: 端口 {port } 已处于运行状态')
        return 
    candidates =[
        os .path .join (script_dir ,'ysp-engine.js'),
        os .path .join (os .getcwd (),'ysp-engine.js'),
        '/app/ysp-engine.js'
    ]
    engine_file =None 
    for p in candidates :
        if os .path .isfile (p ):
            engine_file =p 
            break 
    if not engine_file :
        log ('[引擎] 未找到 ysp-engine.js，Web WASM 伴生引擎未启用')
        return 
    node_bin =shutil .which ('node')
    if not node_bin :
        log ('[引擎] 未检测到 node 可执行程序，Web WASM 伴生引擎未启用 (走设备协议/1080p 回退)')
        return 
    try :
        subp =__import__ ('subprocess')
        companion_proc =subp .Popen (
            [node_bin ,engine_file ,str (port )],
            stdout =subp .DEVNULL ,
            stderr =subp .DEVNULL 
        )
        for _ in range (30 ):
            if is_port_listening (port ):
                log (f'[引擎] Web WASM 伴生引擎 (Node.js) 自动启动成功: 端口 {port }')
                return 
            time .sleep (0.1 )
        if companion_proc .poll ()is not None :
            log ('[引擎] 警告: Web WASM 伴生引擎启动异常退出')
            companion_proc =None 
        else :
            log (f'[引擎] Web WASM 伴生引擎已在后台启动 (端口 {port })')
    except Exception as e :
        log (f'[引擎] Web WASM 伴生引擎启动失败: {e }')
        companion_proc =None 
def stop_companion_engine ():
    global companion_proc 
    if companion_proc is not None :
        p =companion_proc 
        companion_proc =None 
        try :
            if p .poll ()is None :
                p .terminate ()
                try :
                    p .wait (timeout =2.0 )
                except Exception :
                    p .kill ()
            log ('[引擎] Web WASM 伴生引擎 (Node.js) 已停止')
        except Exception :
            pass 
atexit .register (stop_companion_engine )
def _handle_sigterm (signum ,frame ):
    stop_companion_engine ()
    sys .exit (0 )
try :
    signal .signal (signal .SIGTERM ,_handle_sigterm )
except Exception :
    pass 
def main ():
    global resolver ,server_port ,engine_port ,global_channel_dir ,global_ts_cache 
    if os.name == 'nt':
        os.system('') 
    ap =argparse .ArgumentParser (description =f'央视频全频道直播代理（ysp-live {__version__}）')
    ap .add_argument ('port',nargs ='?',type =int ,default =8767 ,help ='监听端口 (默认 8767)')
    ap .add_argument ('--bind',default ='0.0.0.0',help ='监听地址 (默认 0.0.0.0)')
    ap .add_argument ('--data-dir',default =os .environ .get ('YSP_DATA_DIR',''),help ='数据持久化目录 (默认由 YSP_DATA_DIR 环境变量或脚本所在目录决定)')
    ap .add_argument ('--cache-mb',type =int ,default =200 ,help ='TS 分片内存缓存大小 (MB, 默认 200)')
    ap .add_argument ('--no-4k',action ='store_true',help ='不启动设备协议 (仅走 1080p JCE/bkliveinfo)')
    ap .add_argument ('--only-4k',action ='store_true',help ='仅 4K/8K 频道走设备协议 (默认全部 26 个高码率频道走设备协议)')
    ap .add_argument ('--links-per-device',type =int ,default =int (os .environ .get ('YSP_LINKS_PER_DEVICE','6')),help ='单设备高码率链接配额上限 (默认 6, 设为 0 关闭主动轮换)')
    ap .add_argument ('--zap-debounce',type =float ,default =float (os .environ .get ('YSP_ZAP_DEBOUNCE','10.0')),help ='换台防抖秒数: 切台后先出 1080p, 停留超过该秒数才后台请求高码率 (默认 10.0, 设为 0 关闭)')
    ap .add_argument ('--engine-port',type =int ,default =8787 ,help ='Web WASM 引擎端口 (默认 8787)')
    ap .add_argument ('--timeout',type =float ,default =10.0 ,help ='设备协议 HTTP 超时秒数 (默认 10, 注册失败时更快回退 1080p)')
    ap .add_argument ('--no-engine',action ='store_true',help ='不启动 Web WASM 伴生引擎')
    args =ap .parse_args ()
    server_port =args .port 
    engine_port =args .engine_port 
    if args .cache_mb >0 :
        global_ts_cache =TsSegmentCache (max_mb =args .cache_mb )
    here =os .path .dirname (os .path .abspath (__file__ ))
    if not args .no_engine :
        start_companion_engine (here ,engine_port )
    data_dir =args .data_dir or os .environ .get ('YSP_DATA_DIR',here )
    if data_dir and not os .path .exists (data_dir ):
        try :
            os .makedirs (data_dir ,exist_ok =True )
        except OSError :
            data_dir =here 
    test_file =os .path .join (data_dir ,f'.perm_test_{os .getpid ()}')
    try :
        with open (test_file ,'w')as f :
            f .write ('ok')
        os .remove (test_file )
        log (f'[系统] 持久化存储目录: {data_dir } (读写权限正常)')
        # 日志落盘：出问题时能回查时间线（512KB 轮转）
        _LOG_FILE_PATH [0 ]=os .path .join (data_dir ,'gwlog.txt')
        log (f'[系统] 日志文件: {_LOG_FILE_PATH [0 ]}')
        # https 分片黑名单也落盘，冷启动直接走 http，少一次注定失败的往返
        _TS_BLOCKED_PATH [0 ]=os .path .join (data_dir ,'ts_https_blocked.txt')
        _ts_blocked_load ()
    except OSError as e :
        log (f'[系统] 警告: 持久化目录 {data_dir } 写入受限 ({e })，状态将保持内存模式')
    _ ,jce_from_disk =init_jce_identity (data_dir )
    log (f"[系统] JCE 1080p 身份就绪: iOS 50001 ({'已加载持久化状态'if jce_from_disk else '已生成新设备状态'}, 窗口复用 14m)")
    global active_backend_channels 
    only_4k_mode =args .only_4k or (os .environ .get ('YSP_ONLY_4K_DEVICE','').lower ()in ('1','true','yes'))
    links_limit =max (0 ,int (args .links_per_device ))
    if args .no_4k :
        active_backend_channels =set ()
        log ('[系统] 高码率模式: 已禁用 (--no-4k)，全频道走 1080p JCE/bkliveinfo')
    elif only_4k_mode :
        active_backend_channels =set (TRUE_4K_CHANNELS )
        log ('[系统] 高码率模式: 仅 4K/8K 频道走设备协议 (其余走 1080p JCE/bkliveinfo)')
    else :
        active_backend_channels =set (BACKEND_CHANNELS )
        log (f'[系统] 高码率模式: 全部 26 个高码率频道走单设备并发池 (1 台设备, 高码率并发上限: {links_limit } 路, 空闲超 {LINK_IDLE_TIMEOUT }s 释放配额, 换台防抖: {float (args .zap_debounce )}s)')
    engine_args =argparse .Namespace (
    host =args .bind ,port =args .port ,timeout =float (args .timeout ),insecure_tls =False ,cache_ttl =60.0 ,
    stale_while_refresh_ttl =0.0 ,refresh_error_cooldown =5.0 ,playlist_cache_ttl =2.0 ,
    background_refresh_queue_limit =4 ,http_workers =16 ,http_queue_limit =1000 ,
    identity_reset_error_threshold =0 ,identity_reset_cooldown =300.0 ,refresh_interval =1.0 ,
    control_step_jitter_min_ms =0 ,control_step_jitter_max_ms =0 ,heartbeat_interval =30.0 ,
    heartbeat_ttl_guard =60.0 ,session_ttl =7200.0 ,
    meta_json =os .path .join (data_dir ,'proxy-cache-state-rs.json'),
    device_json =os .path .join (data_dir ,'device-state-rs.json'),
    links_per_device =links_limit ,
    zap_debounce =float (args .zap_debounce )
    )
    resolve_paths (engine_args )
    resolver =Resolver (engine_args )
    if not args .no_4k :
        resolver .start_heartbeat ()
        resolver .start_refresh_worker ()
        threading .Thread (target =init_resolver ,daemon =True ,name ='engine-init').start ()
    srv =ThreadingHTTPServer ((args .bind ,args .port ),Handler )
    channels_count =len (global_channel_dir .unique_channels ())
    c_yangshi =len ([c for c in global_channel_dir .unique_channels ()if c ['group']=='央视'])
    c_weishi =len ([c for c in global_channel_dir .unique_channels ()if c ['group']=='卫视'])
    RED_BOLD = '\033[1;31m'
    RESET = '\033[0m'

    log ('====================================================================')
    log (f'ysp-live {__version__} 启动成功: {channels_count } 个独立频道 (央视 {c_yangshi } 路, 卫视 {c_weishi } 路)')
    log (f'全频道订阅:   http://localhost:{args .port }/all.m3u')
    log (f'系统健康度:   http://localhost:{args .port }/health')
    log (f'实时诊断日志: http://localhost:{args .port }/diag')
    log (f'{RED_BOLD}--------------------------------------------------------------------{RESET}')
    log (f'{RED_BOLD}📢 首发地址{RESET}')
    log (f'{RED_BOLD}社区：Gary\'s Club ({AUTHOR_COMMUNITY}){RESET}')
    log (f'{RED_BOLD}频道：Gary\'s Club Channel ({AUTHOR_CHANNEL}){RESET}')
    log (f'{RED_BOLD}⚠️ 其他任何分发渠道均非作者本人！{RESET}')
    log (f'{RED_BOLD}===================================================================={RESET}')
    try :
        srv .serve_forever ()
    except KeyboardInterrupt :
        log ('[系统] 服务已停止')
    finally :
        stop_companion_engine ()
# ============================================================
# Android (Chaquopy) 调用入口
# ------------------------------------------------------------
# 与原版 v9.4 的区别：
#   1. 使用 v20261124 内核（JCE 身份强化 + 单设备高码率并发池）。
#   2. no_4k 默认关闭（即启用设备协议），让 26 个高码率频道 + 4K/8K
#      真正走设备源；不再强制回退 1080p。
#   3. 保留移动端适配：JCE 主路在电视/机顶盒网络不可靠时，非设备频道
#      以 bkliveinfo 为主路（JCE 兜底），避免空列表僵死 2004。
#   4. 服务端不依赖 Node/ysp-engine.js（no_engine 恒为 True），设备协议
#      为纯 Python 实现，可在 Chaquopy 内直接运行。
# ============================================================
def warmup_channel (ch ,jce_only :bool =False ):
    """预热单个频道的 1080p/JCE 播放列表，供启动预热后台线程调用。
    直接走 refresh_once + build_playlist（不等 coalesce 的事件），拉到数据立刻写入
    last_built_playlist，这样用户首次切台能命中 60s 缓存而不是同步冷拉。"""
    try :
        with ch .lock :
            if ch ._starting :
                return False
            ch ._starting =True
            ch .last_access =time .time ()
            ch .segments .clear ()
            ch .order .clear ()
            ch .seen_keys .clear ()
            ch .last_pdt =''
            ch .bk_playlist =''
        try :
            ok =refresh_once (ch ,is_foreground =False ,jce_only =jce_only )
            if ok :
                build_playlist (ch ,holdback =True )
        finally :
            with ch .lock :
                ch ._starting =False
        with ch .lock :
            has_data =bool (ch .segments or ch .bk_playlist )
        # 预热只负责填一次缓存，不启动常驻刷新循环。
        # 之前在这里给全部 64 个频道都开了 refresh_loop，于是每 10 秒就有上百次
        # 「取址 + 拉列表」打向 CDN，一分钟后触发频率风控，全线变 403。
        # 用户真正切到某频道时，ensure_channel() 才会为该频道单独启动刷新循环。
        return has_data
    except Exception :
        try :
            with ch .lock :
                ch ._starting =False
        except Exception :
            pass
        return False

def warmup_all_channels ():
    """启动后**少量**预热高码率频道的播放列表。

    历史教训：早先这里把全部 64 个频道丢进 4 并发预热，每个频道要 3 轮×2 次取址
    再拉列表，启动十几秒内就向上游打出去几百次请求；而 1080p 的 bk 通道在当前
    网络下稳定 403，等于纯粹烧请求换风控（实测启动 11 秒内 40+ 条 403）。
    现在只预热设备协议频道（高码率/4K），限量 8 个、串行、每个间隔 1 秒，
    失败也不回退 bk；其余频道一律等用户切台时按需解析。"""
    def _run ():
        # 必须等设备协议引擎真的就绪再预热。之前固定 sleep 1.5s 就开跑，而引擎
        # 要 4 秒左右才激活，结果预热里每次 JCE 都失败、又回退 bk 打出一串 403。
        for _ in range(80):
            if resolver_ready():
                break
            time .sleep (0.5)
        time .sleep (0.5)
        # 每日首次启动：持久化的设备身份会被上游判 400 失效。旧逻辑只在用户切台
        # 的同步路径里触发 rotate_device_on_400（换新身份 + 重建 session 约 10s），
        # 恰好撞上播放器加载超时 -> 首个央视频道显示超时；换台一次后身份已新就好。
        # 这里在后台预热阶段先对 1 个高码率频道走一次完整解析，把 400→换新→重建
        # 的代价前置到用户还没点台的时机，避免首次切台超时。带冷却，最多一次。
        if resolver is not None :
            try :
                probe_slug =next ((c .slug for c in CHANNEL_MAP .values ()if c .slug in active_backend_channels and c .mode !='bk'),None )
                if probe_slug :
                    # ensure_channel 内部会捕获身份失效的 HTTP 400 并触发
                    # rotate_device_on_400（换新身份 + 重建），正是要前置的代价。
                    resolver .ensure_channel (probe_slug ,force =True )
            except Exception :
                pass
        chs =[c for c in CHANNEL_MAP .values ()if c .slug in active_backend_channels and c .mode !='bk'][:8 ]
        log (f'[系统] 启动预热：{len (chs) } 个高码率频道（仅设备协议，串行）…')
        ok_cnt =0
        tried =0
        fail_streak =0
        for c in chs :
            tried +=1
            ok =False
            try :
                ok =warmup_channel (c ,jce_only =True )
            except Exception :
                ok =False
            if ok :
                ok_cnt +=1
                fail_streak =0
            else :
                fail_streak +=1
                # 连着两个都取不到源，说明这批频道此刻用设备协议就是拿不到
                # （历史日志里每次启动都是 0/8）。继续串行试下去只会白占十几秒、
                # 和用户首次切台抢引擎和网络，干脆收工，等真正切台时按需解析。
                if fail_streak >=2 and ok_cnt ==0 :
                    log ('[系统] 启动预热：首批频道未取到源，本轮提前结束（不影响按需解析）',min_interval =30.0 )
                    break
            time .sleep (1.0 )
        log (f'[系统] 启动预热完成：{ok_cnt }/{tried } 个高码率频道已就绪')
    threading .Thread (target =_run ,daemon =True ,name ='warmup').start ()

def start_server (port =8767 ,bind ='127.0.0.1',no_4k =False ,no_engine =True ,engine_port =8787 ,cache_mb =64 ,links_per_device =6 ,zap_debounce =10.0 ,timeout =10.0 ,data_dir =''):
    """供 Android (Chaquopy) 调用：在后台线程启动 HTTP 服务，不阻塞调用方。"""
    global resolver ,server_port ,global_channel_dir ,global_ts_cache ,_ysp_srv ,MOBILE_BK_PRIMARY
    server_port =port 
    MOBILE_BK_PRIMARY =True 
    if cache_mb >0 :
        global_ts_cache =TsSegmentCache (max_mb =cache_mb )
    # Android 无 Node 运行时：强制不启动 WASM 伴生引擎（设备协议为纯 Python）
    no_engine =True 
    here =os .path .dirname (os .path .abspath (__file__ ))
    if not no_engine :
        start_companion_engine (here ,engine_port )
    data_dir =data_dir or os .environ .get ('YSP_DATA_DIR',here )
    if data_dir and not os .path .exists (data_dir ):
        try :
            os .makedirs (data_dir ,exist_ok =True )
        except OSError :
            data_dir =here 
    test_file =os .path .join (data_dir ,f'.perm_test_{os .getpid ()}')
    try :
        with open (test_file ,'w')as f :
            f .write ('ok')
        os .remove (test_file )
        log (f'[系统] 持久化存储目录: {data_dir } (读写权限正常)')
        # 日志落盘：出问题时能回查时间线（512KB 轮转）
        _LOG_FILE_PATH [0 ]=os .path .join (data_dir ,'gwlog.txt')
        log (f'[系统] 日志文件: {_LOG_FILE_PATH [0 ]}')
        # https 分片黑名单也落盘，冷启动直接走 http，少一次注定失败的往返
        _TS_BLOCKED_PATH [0 ]=os .path .join (data_dir ,'ts_https_blocked.txt')
        _ts_blocked_load ()
    except OSError as e :
        log (f'[系统] 警告: 持久化目录 {data_dir } 写入受限 ({e })，状态将保持内存模式')
    # JCE 1080p 身份（新版 iOS 50001，窗口复用），须在设备协议初始化前就绪
    try :
        _ ,jce_from_disk =init_jce_identity (data_dir )
        log (f"[系统] JCE 1080p 身份就绪: iOS 50001 ({'已加载持久化状态'if jce_from_disk else '已生成新设备状态'})")
    except Exception as e :
        log (f'[系统] JCE 身份初始化异常(可忽略，走bk兜底): {e }')
    global active_backend_channels 
    links_limit =max (0 ,int (links_per_device ))
    # 移动端默认打开高码率设备协议（原先强制 no_4k=True 是 v9.4 的旧限制）
    if no_4k :
        active_backend_channels =set ()
        log ('[系统] 高码率模式: 已禁用 (no_4k)，全频道走 1080p JCE/bkliveinfo')
    else :
        active_backend_channels =set (BACKEND_CHANNELS )
        log (f'[系统] 高码率模式: 已启用，{len (active_backend_channels) } 个频道走设备协议 (并发上限 {links_limit } 路)')
    engine_args =argparse .Namespace (
    host =bind ,port =port ,timeout =float (timeout ),insecure_tls =False ,cache_ttl =60.0 ,
    stale_while_refresh_ttl =0.0 ,refresh_error_cooldown =5.0 ,playlist_cache_ttl =2.0 ,
    background_refresh_queue_limit =4 ,http_workers =16 ,http_queue_limit =1000 ,
    identity_reset_error_threshold =0 ,identity_reset_cooldown =300.0 ,refresh_interval =1.0 ,
    control_step_jitter_min_ms =0 ,control_step_jitter_max_ms =0 ,heartbeat_interval =30.0 ,
    heartbeat_ttl_guard =60.0 ,session_ttl =7200.0 ,
    meta_json =os .path .join (data_dir ,'proxy-cache-state-rs.json'),
    device_json =os .path .join (data_dir ,'device-state-rs.json'),
    links_per_device =links_limit ,
    zap_debounce =float (zap_debounce )
    )
    resolve_paths (engine_args )
    resolver =Resolver (engine_args )
    if not no_4k :
        resolver .start_heartbeat ()
        resolver .start_refresh_worker ()
        threading .Thread (target =init_resolver ,daemon =True ,name ='engine-init').start ()
    _ysp_srv =ThreadingHTTPServer ((bind ,port ),Handler )
    # 移动端 1080p 适配见 refresh_once 中的 MOBILE_BK_PRIMARY 标志：
    # 非设备频道统一走 bk 主路（JCE 在电视端易被限/空 m3u8），高码率走设备协议。
    log ('[系统] 移动端模式: 1080p 以 bkliveinfo 为主路(JCE兜底)，高码率走设备协议')
    channels_count =len (global_channel_dir .unique_channels ())
    c_yangshi =len ([c for c in global_channel_dir .unique_channels ()if c ['group']=='央视'])
    c_weishi =len ([c for c in global_channel_dir .unique_channels ()if c ['group']=='卫视'])
    log ('====================================================================')
    log (f'ysp-live (Android) 启动: {channels_count } 频道 (央视 {c_yangshi } / 卫视 {c_weishi }) 监听 {bind }:{port }')
    try :
        with open ('/proc/uptime')as _uf :
            _up =float (_uf .read ().split ()[0 ])
        log (f'[系统] 设备已开机 {_up :.0f}s；取址出口顺序 {_bk_family_order ()}')
    except Exception :
        pass 
    log (f'订阅: http://127.0.0.1:{port }/all.m3u  (诊断: /diag)')
    # 后台探测 IPv6 出口真实性：不通则预拉黑，让首个频道请求直接走 IPv4，
    # 避免冷启动第一条流白等连接超时撞加载超时（详见 probe_ipv6_egress）。
    threading .Thread (target =probe_ipv6_egress ,daemon =True ,name ='ipv6-probe').start ()
    threading .Thread (target =_ysp_srv .serve_forever ,daemon =True ,name ='ysp-http').start ()
    # 启动后台预热：v1.0.10 验证过、v2.0.0 换内核丢失的机制。
    # 首次切台不用再同步冷拉 15s，改善“没看过的台慢/弹错、看过的台快”的体验差异。
    warmup_all_channels ()

def stop_server ():
    """停止后台 HTTP 服务。"""
    global _ysp_srv 
    try :
        if _ysp_srv is not None :
            _ysp_srv .shutdown ()
            _ysp_srv .server_close ()
    except Exception as e :
        log (f'[系统] 停止服务异常: {e }')
    stop_companion_engine ()

_ysp_srv =None 
if __name__ =='__main__':
    main ()

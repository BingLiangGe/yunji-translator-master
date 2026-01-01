local ID = KEYS[1]

--token列表的REDIS-KEY
local AUTH_TOKEN_LIST_KEY = KEYS[2];

--存放使用中的tokenMap的REDIS-KEY
local USER_TOKEN_MAP_KEY = KEYS[3];

--存放获取时间的timeMap的REDIS-KEY
local USER_TOKEN_TIME_MAP_KEY = KEYS[4];

--获取TOKEN对象
local AUTH_TOKEN_JSON = redis.call("HGET", USER_TOKEN_MAP_KEY, ID);
if (AUTH_TOKEN_JSON)
then
    --删除获取时间
    redis.call("HDEL", USER_TOKEN_TIME_MAP_KEY, ID);
    --删除已使用的tokenMap中的该IMEI对应的token
    redis.call("HDEL", USER_TOKEN_MAP_KEY, ID);
    --将TOKEN对象重新回归可用队列
    redis.call("LPUSH", AUTH_TOKEN_LIST_KEY, AUTH_TOKEN_JSON);
    return "true";
end

return "false";

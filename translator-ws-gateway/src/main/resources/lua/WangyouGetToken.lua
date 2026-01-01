local ID = KEYS[1]

--token列表的REDIS-KEY
local AUTH_TOKEN_LIST_KEY = KEYS[2];

--存放使用中的tokenMap的REDIS-KEY
local USER_TOKEN_MAP_KEY = KEYS[3];

--存放获取时间的timeMap的REDIS-KEY
local USER_TOKEN_TIME_MAP_KEY = KEYS[4];

--存放使用中的tokenMap的REDIS-KEY
local USE_TIME = ARGV[1];

--从redis的列表中取出并且移除一个token
local AUTH_TOKEN_JSON = redis.call("RPOP", AUTH_TOKEN_LIST_KEY);

if (AUTH_TOKEN_JSON)
then
    --存放至已使用的tokenMap进行管理
    redis.call("HSET", USER_TOKEN_MAP_KEY, ID, AUTH_TOKEN_JSON);

    --顺便保存一份获取token的时间
    redis.call("HSET", USER_TOKEN_TIME_MAP_KEY, ID, USE_TIME);

    --返回该token对象
    return AUTH_TOKEN_JSON;
end

return "null";
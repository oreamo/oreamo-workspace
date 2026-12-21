INSERT INTO TB_LLM_CONFIG(LLM_KEY, LLM_TYPE, LLM_PROVIDER, LLM_MODEL, LLM_API_KEY, IS_DEFAULT, DATA_STATUS)
VALUES ('oreamo-generation', 'GENERATION', 'NVIDIA', 'nvidia/nemotron-3.5-super-vl-120b-a12b', 'temp', TRUE, 'ENABLED')
     , ('oreamo-embedding', 'EMBEDDING', 'NVIDIA', 'nvidia/nemotron-3.5-embed-1b', 'temp', TRUE, 'ENABLED');

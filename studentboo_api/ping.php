<?php
header("Content-Type: application/json; charset=utf-8");   
include "koneksi.php";                                      

echo json_encode(array("result" => "SUCCESS"));
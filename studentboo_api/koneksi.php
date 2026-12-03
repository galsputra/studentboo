<?php
header("Access-Control-Allow-Origin: *");             

mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try {
   
    $c = new mysqli("localhost", "root", "", "studentboo");
    $c->set_charset("UTF8");                          
} catch (Exception $e) {
    $info = array(
        "result"  => "ERROR",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}